"""semantic-section-v3 语义切分：章节优先、递归降级、重叠保上下文。

- 章节边界（### / #### / 子标题 / 原文块注释）是首选切分点；
- 超长正文按「段落 → 句子 → 固定窗口」递归降级，保证不丢内容；
- 同一章节的连续正文块带一小段尾部重叠，降低跨块语义断裂；
- 输出父子两级检索块，字段与 docs/superpowers/specs/2026-11-30-RAG切片策略设计.md §5 保持一致。

只做纯文本 → 块列表的转换，不做文件读写，便于单测与复用。
"""
import re

MIN_CHUNK = 60        # 小于此长度不单独成块，向后合并
TARGET_CHUNK = 300    # 达到后优先在下一个自然边界切分
MAX_CHUNK = 500       # 正文硬上限
CODE_MAX_CHUNK = 900  # 代码块单块上限
OVERLAP_CHARS = 80    # 同章节连续正文块的重叠上下文字符数

ANCHOR = re.compile(r'<a id="project-(\d+)-level-(\d+)"></a>')
COMMENT = re.compile(r'<!--\s*原文(?:正文块|表)\s*(\d+)')
HEADING = re.compile(r'^(#{3,4})\s+(.*?)\s*$')
SUBHEAD = re.compile(r'^(?:（[一二三四五六七八九十]+）|\d{1,2}[\.、])\s*\S')
DEVICE_LABEL = re.compile(r'^\s*((?:R|S|SW|LSW)\d+)\s*[：:]?\s*$', re.I)
PROMPT = re.compile(r'^\s*(?:<([^>]+)>|\[([^\]]+)\])\s*(.+)$')
ROLE = re.compile(r'^(?:R\d+|S\d+|SW\d+|LSW\d+)$', re.I)
IP = re.compile(r'\b(?:\d{1,3}\.){3}\d{1,3}\b')
FENCE = re.compile(r'^\s*```')
TABLE_ROW = re.compile(r'^\s*\|')


class _Chunker:
    def __init__(self, file_name, conflict_levels=(), verified_levels=()):
        self.file_name = file_name
        self.conflict_levels = set(conflict_levels)
        self.verified_levels = set(verified_levels)

        self.levels = []
        self.chunks = []
        self.stats = dict(dropped=0, short=0, overlapped=0, recursive=0)
        # 同一父块下最近一个正文块的尾部，用于生成重叠切片。
        self.overlap_tail = {}

        self.level = None
        self.level_title = ''
        self.section_heading = ''
        self.sub_heading = ''
        self.section_seq = 0
        self.section_id = ''
        self.block_id = None
        self.section_chunk_seq = {}

        self.buf = []
        self.buf_start = 0
        self.buf_end = 0

        self.in_code = False
        self.code_lines = []
        self.code_start = 0

        self.in_table = False
        self.table_lines = []
        self.table_start = 0

        self.counters = {}
        self.last_line = 0

    # —— 对外主循环 ——
    def feed(self, line_no, line):
        self.last_line = line_no

        anchor = ANCHOR.match(line)
        if anchor:
            self._close_level()
            pid = 'p{0:02d}'.format(int(anchor.group(1)))
            lid = 'p{0:02d}-l{1:02d}'.format(int(anchor.group(1)), int(anchor.group(2)))
            self.level = dict(id=lid, projectId=pid, title='', headingPath=[])
            self.levels.append(self.level)
            self.level_title, self.section_heading, self.sub_heading = '', '', ''
            self.section_id, self.section_seq, self.block_id = '', 0, None
            return
        if self.level is None:
            return

        if self.in_code:
            if FENCE.match(line):
                self.in_code = False
                self._emit_code(self.code_lines, self.code_start, line_no)
                self.code_lines = []
            else:
                self.code_lines.append(line)
            return

        if self.in_table:
            if TABLE_ROW.match(line):
                self.table_lines.append(line)
                return
            self.in_table = False
            self._emit_table(self.table_lines, self.table_start)
            self.table_lines = []
            # 表格结束行继续按普通行处理

        if FENCE.match(line):
            self._flush_prose(force=True)
            self.in_code = True
            self.code_start = line_no
            self.code_lines = []
            return

        if TABLE_ROW.match(line):
            self._flush_prose(force=True)
            self.in_table = True
            self.table_start = line_no
            self.table_lines = [line]
            return

        heading = HEADING.match(line)
        if heading:
            level_mark, text = heading.group(1), heading.group(2)
            self._flush_prose(force=True)
            if len(level_mark) == 3:
                self.level_title = text
                self.level['title'] = text
                self.section_heading, self.sub_heading = '', ''
            else:
                self.section_heading, self.sub_heading = text, ''
            self._new_section()
            return

        if SUBHEAD.match(line) and len(line.strip()) <= 40:
            self._flush_prose(force=True)
            self.sub_heading = line.strip()
            self._new_section()
            return

        comment = COMMENT.match(line)
        if comment:
            self._flush_prose(force=True)
            self.block_id = int(comment.group(1))
            self._new_section()
            return

        if line.lstrip().startswith('<!--'):
            return

        if not line.strip():
            if self.buf:
                self.buf.append('')
            self._flush_prose(force=False)
            return

        self._append_prose(line_no, line)

    def finish(self):
        self._close_level()
        return dict(levels=self.levels, chunks=self.chunks, stats=self.stats)

    # —— 小节与块输出 ——
    def _new_section(self):
        self.section_seq += 1
        self.section_id = '{0}-sec{1:03d}'.format(self.level['id'], self.section_seq)

    def _heading_path(self):
        path = [self.level_title] if self.level_title else []
        if self.section_heading:
            path.append(self.section_heading)
        if self.sub_heading:
            path.append(self.sub_heading)
        return path

    def _append_prose(self, line_no, line):
        if not self.buf:
            self.buf_start = line_no
        current = len('\n'.join(self.buf))
        if current >= MIN_CHUNK and current + len(line) + 1 > MAX_CHUNK:
            self._flush_prose(force=True)
            self.buf_start = line_no
        if len(line) > MAX_CHUNK:
            # 超长单行：按段落 → 句子 → 固定窗口递归降级，避免整段被截断。
            self.stats['recursive'] += 1
            for piece in self._split_recursive(line, MAX_CHUNK):
                self.buf.append(piece)
                self.buf_end = line_no
                self._flush_prose(force=True)
            return
        self.buf.append(line.rstrip())
        self.buf_end = line_no

    def _flush_prose(self, force):
        while self.buf and not self.buf[-1].strip():
            self.buf.pop()
        if not self.buf:
            self.buf = []
            return
        body = '\n'.join(self.buf).strip()
        if not body:
            self.buf = []
            return
        if len(body) < MIN_CHUNK and not force:
            # 太短：保留缓冲继续与下一段合并
            return
        for piece in self._split_recursive(body, MAX_CHUNK):
            self._emit(piece, self.buf_start, self.buf_end, kind='prose', commands=[], devices=[])
        self.buf = []

    @staticmethod
    def _sentence_boundary(text, limit):
        window = text[:limit]
        for mark in ('。', '；', '！', '？', '\n'):
            pos = window.rfind(mark)
            if pos > limit // 2:
                return pos + 1
        return limit

    @staticmethod
    def _split_recursive(text, limit):
        """超长文本递归降级：段落 → 句子 → 固定窗口，并尽量把小片段合并回 limit 内。"""
        blocks = [block.strip('\n') for block in re.split(r'\n\s*\n', text.strip()) if block.strip()]
        pieces = []
        for block in blocks:
            for piece in _Chunker._split_block(block, limit):
                # 小段落优先与上一片合并，避免产生大量碎片块。
                if pieces and len(pieces[-1]) + len(piece) + 2 <= limit:
                    pieces[-1] = pieces[-1] + '\n\n' + piece
                else:
                    pieces.append(piece)
        return pieces or [text.strip()]

    @staticmethod
    def _split_block(block, limit):
        if len(block) <= limit:
            return [block]
        sentences, rest = [], block
        while len(rest) > limit:
            cut = _Chunker._sentence_boundary(rest, limit)
            if cut <= 0 or cut >= len(rest):
                cut = limit
            sentences.append(rest[:cut].strip())
            rest = rest[cut:].strip()
        if rest:
            sentences.append(rest)
        # 单句仍超长时降级为固定窗口。
        pieces = []
        for sentence in sentences:
            if len(sentence) <= limit:
                pieces.append(sentence)
            else:
                pieces.extend(sentence[i:i + limit].strip() for i in range(0, len(sentence), limit))
        return [piece for piece in pieces if piece]

    def _emit_code(self, lines, start, end):
        while lines and not lines[-1].strip():
            lines.pop()
        if not lines:
            return
        for piece in self._code_pieces(lines):
            body = '\n'.join(piece).strip()
            if not body:
                continue
            commands = self._commands(piece)
            devices = self._devices(piece)
            self._emit(body, start, end, kind='code', commands=commands, devices=devices)

    def _code_pieces(self, lines):
        groups, cur, cur_dev = [], [], None
        for line in lines:
            dev = self._device_of(line)
            if dev and cur_dev and dev != cur_dev and cur:
                groups.append(cur)
                cur = []
            if dev:
                cur_dev = dev
            cur.append(line)
        if cur:
            groups.append(cur)

        # 同一设备会话内按“命令起始行”再切，保证单条命令与它的回显不被拆开。
        pieces = []
        for group in groups:
            pieces.extend(self._split_code_group(group))
        return pieces

    @staticmethod
    def _split_code_group(lines):
        out, cur = [], []
        for line in lines:
            starts_command = bool(PROMPT.match(line))
            if cur and starts_command and len('\n'.join(cur + [line])) > MAX_CHUNK:
                out.append(cur)
                cur = []
            cur.append(line)
            # 单条命令与回显本身超长时才允许越过常规上限，最多到 CODE_MAX_CHUNK。
            if len('\n'.join(cur)) > CODE_MAX_CHUNK - 40:
                out.append(cur)
                cur = []
        if cur:
            out.append(cur)
        return out

    @staticmethod
    def _device_of(line):
        label = DEVICE_LABEL.match(line)
        if label:
            return label.group(1).upper()
        prompt = PROMPT.match(line)
        if prompt:
            host = (prompt.group(1) or prompt.group(2)).split('-')[0].strip()
            if ROLE.match(host):
                return host.upper()
        return None

    @staticmethod
    def _devices(lines):
        seen = []
        for line in lines:
            dev = _Chunker._device_of(line)
            if dev and dev not in seen:
                seen.append(dev)
        return seen

    @staticmethod
    def _commands(lines):
        result = []
        for line in lines:
            match = PROMPT.match(line)
            if not match:
                continue
            command = match.group(3).split('//')[0].strip()
            if command and not re.match(r'^\d', command) and command not in result:
                result.append(command)
        return result

    def _emit_table(self, lines, start):
        while lines and not lines[-1].strip():
            lines.pop()
        if not lines:
            return
        body = '\n'.join(lines).strip()
        self._emit(body, start, self.last_line, kind='table', commands=[], devices=[])

    def _emit(self, body, start, end, kind, commands, devices):
        level_id = self.level['id']
        heading_path = self._heading_path()
        parent_id = self.section_id or '{0}-sec000'.format(level_id)
        seq_in_section = self.section_chunk_seq.get(self.section_id, 0) + 1
        raw_body = body
        if kind == 'prose':
            # 同一章节的后续正文块带上一块尾部重叠，避免跨块语义断裂。
            overlap = self.overlap_tail.get(parent_id, '')
            if seq_in_section > 1 and overlap:
                body = '…' + overlap + '\n' + body
                self.stats['overlapped'] += 1
            self.overlap_tail[parent_id] = self._overlap_tail(raw_body)
        else:
            self.overlap_tail.pop(parent_id, None)
        prefix = ''
        if len(heading_path) >= 2:
            prefix = '【{0} / {1}】'.format(level_id, ' / '.join(heading_path))
        content = (prefix + '\n' + body) if prefix else body
        if len(content) < 40:
            self.stats['short'] += 1

        block_key = self.block_id if self.block_id is not None else 0
        counter_key = (level_id, block_key)
        self.counters[counter_key] = self.counters.get(counter_key, 0) + 1
        self.section_chunk_seq[self.section_id] = seq_in_section

        chunk_type = 'configuration' if commands else ('output_sample' if kind == 'code' else ('table' if kind == 'table' else 'concept'))
        device = devices[0] if len(devices) == 1 else ''
        self.chunks.append(dict(
            id='{0}-b{1}-c{2:03d}'.format(level_id, block_key, self.counters[counter_key]),
            levelId=level_id,
            parentId=parent_id,
            blockId=block_key,
            seq=seq_in_section,
            headingPath=heading_path,
            deviceId=device,
            type=chunk_type,
            content=content,
            charLen=len(content),
            commands=commands,
            entities=list(dict.fromkeys(IP.findall(raw_body))),
            reviewStatus=self._status(level_id, commands),
            source='{0}:{1}-{2}'.format(self.file_name, start, end),
        ))

    @staticmethod
    def _overlap_tail(text, limit=OVERLAP_CHARS):
        """取上一块尾部作为下一块的重叠上下文，尽量从句子边界开始。"""
        if not text:
            return ''
        tail = text[-limit:]
        for mark in ('。', '；', '！', '？', '\n'):
            pos = tail.find(mark)
            if 0 <= pos < len(tail) // 2:
                return tail[pos + 1:].strip()
        return tail.strip()

    def _status(self, level_id, commands):
        if level_id in self.conflict_levels:
            return 'conflict'
        if level_id in self.verified_levels and commands and not any('routing-table' in c for c in commands):
            return 'verified'
        return 'unreviewed'

    def _close_level(self):
        self._flush_prose(force=True)
        if self.in_table and self.table_lines:
            self._emit_table(self.table_lines, self.table_start)
            self.table_lines, self.in_table = [], False
        if self.in_code and self.code_lines:
            self._emit_code(self.code_lines, self.code_start, self.last_line)
            self.code_lines, self.in_code = [], False
        if self.level is not None:
            self.level['headingPath'] = [self.level_title] if self.level_title else []
        self.buf = []


def chunk_document(text, file_name, conflict_levels=(), verified_levels=()):
    """把整篇 Markdown 切成 levels + chunks；返回纯数据结构，便于落盘与单测。"""
    chunker = _Chunker(file_name, conflict_levels, verified_levels)
    for line_no, line in enumerate(text.splitlines(), 1):
        chunker.feed(line_no, line)
    return chunker.finish()
