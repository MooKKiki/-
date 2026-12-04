#!/usr/bin/env python3
"""按 semantic-section-v3 方案切分 HCNA 命令回显知识文档。

源文档是教材整理稿，没有 project/level 锚点。这里在内存中做一层结构适配：
- 每一“章”映射为一个 level，产物里统一命名为 hcna-lN（跨关卡全文检索语料）；
- 每节映射为 section（####），每个步骤映射为 sub-heading；
- 每条命令与其回显合并进同一代码块，保证“命令 + 输出”不被拆开；
- 每条命令前插入“原文正文块”注释，使每条命令拥有独立父块，避免检索时同一步骤内互相去重。

切片算法本身复用 scripts/kb/chunk.py 的 chunk_document，不另写切分逻辑。
"""
import json
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'scripts'))
from kb.chunk import chunk_document  # noqa: E402

SOURCE = ROOT / 'docs/knowledge-base/HCNA-eNSP-命令回显.md'
OUT = ROOT / 'docs/knowledge-base/HCNA-eNSP-命令回显.chunks.jsonl'
REPORT = ROOT / 'docs/knowledge-base/HCNA-eNSP-命令回显.chunks.report.json'

# p90 专供教材回显语料，避免与 p01-p18 实验关卡共用 level 命名空间。
PROJECT_NO = 90

CHAPTER = re.compile(r'^##\s+(第.+章.*)$')
SECTION = re.compile(r'^###\s+(.+)$')
STEP = re.compile(r'^####\s+(.+)$')
CMD_META = re.compile(r'^\*\*命令\*\*\s*[（(](.*?)[）)]\s*$')
ECHO_LABEL = re.compile(r'^\*\*回显.*\*\*\s*$')
FENCE = re.compile(r'^\s*```')
# chunker 只识别 <> / [] 两种提示符；教材里 PC 的 “PC>” 命令需单独补录。
PC_PROMPT = re.compile(r'^[A-Za-z][\w-]*>\s*(.+)$')
# 完整手册已带 project/level 锚点，仅需把 pNN-l01 换成 hcna-lNN 命名空间。
MANUAL_LEVEL = re.compile(r'p(\d{2})-l01')


def read_fence(lines, open_at):
    """读取从 open_at 开始的围栏代码块，返回（正文行, 围栏结束后的下一行索引）。"""
    body = []
    i = open_at + 1
    while i < len(lines) and not FENCE.match(lines[i]):
        body.append(lines[i])
        i += 1
    return body, i + 1


def adapt(lines):
    """把教材结构改写成 chunk_document 可识别的结构。"""
    out = []
    chapter = 0
    block = 0
    i = 0
    while i < len(lines):
        line = lines[i]
        line = line.rstrip()

        match = CHAPTER.match(line)
        if match:
            chapter += 1
            out.append('<a id="project-{0:02d}-level-{1:02d}"></a>'.format(PROJECT_NO, chapter))
            out.append('### ' + match.group(1).strip())
            i += 1
            continue

        match = SECTION.match(line)
        if match:
            out.append('#### ' + match.group(1).strip())
            i += 1
            continue

        match = STEP.match(line)
        if match:
            # 全角句点归一化，保证命中 chunker 的 SUBHEAD（1. xxx / （一）xxx）。
            title = match.group(1).strip().replace('．', '.').replace('　', ' ')
            out.append(title)
            i += 1
            continue

        match = CMD_META.match(line)
        if match:
            meta = match.group(1).strip()
            # 向后找到命令围栏；找不到说明结构异常，保留原行交由后续兜底。
            j = i + 1
            while j < len(lines) and not FENCE.match(lines[j]):
                j += 1
            if j >= len(lines):
                out.append(line)
                i += 1
                continue

            cmd_lines, after_cmd = read_fence(lines, j)

            # 命令之后可选地跟一个“回显（成功/失败示例）”围栏。
            k = after_cmd
            while k < len(lines) and not lines[k].strip():
                k += 1
            output_lines = []
            if k < len(lines) and ECHO_LABEL.match(lines[k].strip()):
                k += 1
                while k < len(lines) and not lines[k].strip():
                    k += 1
                if k < len(lines) and FENCE.match(lines[k]):
                    output_lines, k = read_fence(lines, k)
                else:
                    k = after_cmd
            else:
                k = after_cmd

            block += 1
            out.append('<!-- 原文正文块 {0} -->'.format(block))
            out.append('<!-- 命令：{0} -->'.format(meta))
            out.append('```text')
            out.extend(cmd_lines)
            out.extend(output_lines)
            out.append('```')
            i = k
            continue

        if ECHO_LABEL.match(line.strip()):
            i += 1
            continue

        out.append(line)
        i += 1
    return out


def classify(chunk):
    """代码块带命令行与回显时归为 output_sample。"""
    body = chunk['content']
    if body.startswith('【') and '\n' in body:
        body = body.split('\n', 1)[1]
    lines = [line for line in body.splitlines() if line.strip()]
    return 'output_sample' if len(lines) >= 2 else 'configuration'


def backfill_pc_command(chunk):
    """PC>arp -a 这类提示符不在 chunker 的识别范围内，从正文首行补 commands。"""
    if chunk['commands']:
        return
    body = chunk['content']
    if body.startswith('【') and '\n' in body:
        body = body.split('\n', 1)[1]
    for line in body.splitlines():
        match = PC_PROMPT.match(line.strip())
        if match:
            chunk['commands'] = [match.group(1).strip()]
            return


def chunks_from(path):
    """把回显文档切片；levelId 统一为 hcna-lXX，标识跨关卡全文检索语料。"""
    text = path.read_text(encoding='utf-8')
    lines = adapt(text.splitlines())
    chunks = chunk_document('\n'.join(lines), path.name)['chunks']
    for chunk in chunks:
        if chunk['type'] in ('configuration', 'output_sample'):
            chunk['type'] = classify(chunk)
        backfill_pc_command(chunk)
        chunk['id'] = chunk['id'].replace('p{0:02d}-l'.format(PROJECT_NO), 'hcna-l')
        chunk['levelId'] = chunk['levelId'].replace('p{0:02d}-l'.format(PROJECT_NO), 'hcna-l')
        chunk['parentId'] = chunk['parentId'].replace('p{0:02d}-l'.format(PROJECT_NO), 'hcna-l')
        chunk['content'] = chunk['content'].replace('p{0:02d}-l'.format(PROJECT_NO), 'hcna-l')
        chunk['charLen'] = len(chunk['content'])
    return chunks


def inject_blocks(text):
    """在章节/步骤标题前插入原文正文块标记，给每个检索单元独立 parentId。"""
    out, block = [], 0
    in_code = False
    for line in text.splitlines():
        if FENCE.match(line):
            in_code = not in_code
            out.append(line)
            continue
        if not in_code and re.match(r'^#{4,6}\s+', line):
            block += 1
            out.append('<!-- 原文正文块 {0} -->'.format(block))
        out.append(line)
    return '\n'.join(out)


def chunks_from_manual(path):
    """切分已带锚点的完整手册，并把 level 统一为 hcna-lNN。"""
    text = inject_blocks(path.read_text(encoding='utf-8'))
    chunks = chunk_document(text, path.name)['chunks']
    for chunk in chunks:
        for key in ('id', 'levelId', 'parentId', 'content'):
            chunk[key] = MANUAL_LEVEL.sub(lambda m: 'hcna-l' + m.group(1), chunk[key])
        backfill_pc_command(chunk)
        chunk['charLen'] = len(chunk['content'])
    return chunks


def main():
    chunks = chunks_from(SOURCE)

    OUT.write_text(
        ''.join(json.dumps(chunk, ensure_ascii=False) + '\n' for chunk in chunks),
        encoding='utf-8')

    sizes = [chunk['charLen'] for chunk in chunks]
    commands = [cmd for chunk in chunks for cmd in chunk['commands']]
    report = {
        'source': SOURCE.relative_to(ROOT).as_posix(),
        'chunkerVersion': 'semantic-section-v3',
        'levelIdPrefix': 'hcna-l',
        'levelCount': len({chunk['levelId'] for chunk in chunks}),
        'chunkCount': len(chunks),
        'types': dict(Counter(chunk['type'] for chunk in chunks)),
        'reviewStatus': dict(Counter(chunk['reviewStatus'] for chunk in chunks)),
        'charLen': {
            'min': min(sizes),
            'max': max(sizes),
            'avg': round(sum(sizes) / len(sizes), 1),
            'lt40': sum(1 for size in sizes if size < 40),
            'gt900': sum(1 for size in sizes if size > 900),
        },
        'chunksWithCommands': sum(1 for chunk in chunks if chunk['commands']),
        'distinctCommands': len(set(commands)),
        'headingPathCoverage': sum(1 for chunk in chunks if len(chunk['headingPath']) >= 2),
        'samples': [chunk['id'] for chunk in chunks[:3]],
    }
    REPORT.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')

    print(json.dumps(report, ensure_ascii=False, indent=2))
    print('chunks ->', OUT)
    print('report ->', REPORT)


if __name__ == '__main__':
    main()
