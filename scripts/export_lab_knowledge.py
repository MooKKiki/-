"""Export raw lab text to archive; never overwrite the manually curated knowledge base."""

import argparse
import hashlib
import html
import re
from pathlib import Path
from xml.etree import ElementTree as ET
from zipfile import ZipFile


ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / '虚拟仿真实验汇总1023.docx'
OUTPUT = ROOT / 'docs' / 'knowledge-base' / 'archive' / '虚拟仿真实验知识库-原文导出.md'
W = '{http://schemas.openxmlformats.org/wordprocessingml/2006/main}'
NUMBERS = '一二三四五六七八九十'
HEADING = re.compile(rf'^(项目|关卡)([{NUMBERS}]+)(?:\s|$)')
SUBHEADING = re.compile(rf'^[（(][{NUMBERS}]+[）)]')


def read_paragraph(node):
    chars = {W + 'tab': '\t', W + 'br': '\n', W + 'cr': '\n',
             W + 'noBreakHyphen': '\u2011', W + 'softHyphen': '\u00ad'}
    return ''.join((element.text or '') if element.tag == W + 't' else chars.get(element.tag, '')
                   for element in node.iter())


def literal(lines):
    content = '\n'.join(lines)
    fence = '`' * max(3, 1 + max(map(len, re.findall(r'`+', content)), default=0))
    return [f'{fence}text', content, fence, '']


def export(source):
    with source.open('rb') as stream:
        digest = hashlib.sha256(stream.read()).hexdigest()
        stream.seek(0)
        with ZipFile(stream) as archive:
            body = ET.fromstring(archive.read('word/document.xml')).find(W + 'body')
            comments = ET.fromstring(archive.read('word/comments.xml'))

    sections, toc = [], []
    project = level = 0
    count = {'levels': 0, 'tables': 0, 'comments': 0}
    note_locations = {}

    for position, node in enumerate(body, 1):
        for marker in node.iter(W + 'commentRangeStart'):
            note_locations[marker.get(W + 'id')] = position
        if node.tag == W + 'tbl':
            count['tables'] += 1
            sections.extend([f'<!-- 原文表 {count["tables"]}；正文块 {position} -->', ''])
            for row in node.findall(W + 'tr'):
                cells = row.findall(W + 'tc')
                if len(cells) != 1:
                    raise ValueError(f'Unexpected multi-column table at source block {position}')
                lines = [read_paragraph(p) for p in cells[0].findall(W + 'p')]
                sections.extend(literal(lines))
            continue
        if node.tag != W + 'p':
            continue
        raw = read_paragraph(node)
        if not raw.strip():
            continue
        # The source has one non-empty auto-numbered paragraph starting at （2）.
        num_id = node.find(f'{W}pPr/{W}numPr/{W}numId')
        if num_id is not None and num_id.get(W + 'val') == '1':
            raw = '（2）' + raw
        heading = HEADING.match(raw.strip())
        label = html.escape(raw.strip(), quote=False)
        if heading:
            number = NUMBERS.index(heading[2]) + 1
            if heading[1] == '项目':
                project = number
                anchor, marker, prefix = f'project-{project:02}', '##', ''
            else:
                level = number
                count['levels'] += 1
                anchor, marker, prefix = f'project-{project:02}-level-{level:02}', '###', '  '
            toc.append(f'{prefix}- [{label}](#{anchor})')
            sections.extend([f'<a id="{anchor}"></a>', '', f'{marker} {label}', '',
                             f'<!-- 原文正文块 {position} -->', ''])
        elif SUBHEADING.match(label):
            sections.extend([f'#### {label}', ''])
        elif raw.lstrip().startswith(('<', '[')) and re.match(r'^\s*(?:<[^>]+>|\[[^\]]+\])\s*\S', raw):
            sections.extend(literal([raw]))
        else:
            sections.extend([html.escape(raw, quote=False), ''])

    count['comments'] = len(comments)
    title = ['# 虚拟仿真实验知识库', '',
             f'来源：`{source.name}`。按原文项目、关卡和顺序整理；含 {count["levels"]} 个关卡标题、'
             f'{count["tables"]} 个原文表格，以及附录中的 {count["comments"]} 条批注。', '',
             '配置命令、设备提示符、文字回显、接口、IP、掩码及图注保留原文。表格中的各行以文本块展示。'
             '图片不入库，也未做 OCR；只写在图片里的参数不在本库中。原文样例回显不代表当前仿真状态。', '',
             '项目二在原文中标记为另有文件，当前知识库只保留该条目。命令与步骤供检索和查看，不作为自动执行脚本。', '',
             f'<!-- 来源 SHA-256: {digest} -->', '', '## 目录', '', *toc, '',
             '- [原文批注](#source-comments)', '']
    appendix = ['<a id="source-comments"></a>', '', '## 原文批注', '',
                '正文块编号按 DOCX 正文的直属元素从 1 开始计数。批注保留文字及位置，不包含批注人员信息。', '']
    for note in comments:
        note_id = note.get(W + 'id')
        appendix.extend([f'批注 {note_id}（正文块 {note_locations.get(note_id, "未定位")}）', ''])
        appendix.extend(literal([read_paragraph(p) for p in note.findall(W + 'p')]))
    return '\n'.join(title + sections + appendix), count


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true', help='check that Markdown matches the DOCX')
    args = parser.parse_args()
    content, count = export(SOURCE)
    if args.check:
        if OUTPUT.read_text(encoding='utf-8') != content:
            parser.exit(1, 'Knowledge base does not match the source.\n')
    else:
        OUTPUT.parent.mkdir(parents=True, exist_ok=True)
        OUTPUT.write_text(content, encoding='utf-8', newline='\n')
    print(f'Knowledge base: {count["levels"]} levels, {count["tables"]} tables, {count["comments"]} comments')


if __name__ == '__main__':
    main()
