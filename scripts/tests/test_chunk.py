"""semantic-section-v3 切分单测：覆盖章节切分、递归降级、重叠上下文、代码块/表格不切与前缀继承。"""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from kb.chunk import chunk_document  # noqa: E402

HEAD = '<a id="project-01-level-01"></a>\n### 关卡一  基础配置\n<!-- 原文正文块 5 -->\n'


def run(body):
    return chunk_document(HEAD + body, '样本.md')


class ChunkTest(unittest.TestCase):
    def test_short_paragraphs_merge_forward(self):
        para = '每段都不到六十个字的说明文字，用于验证向后合并行为。'  # 26 字
        data = run('{0}\n\n{0}\n\n'.format(para))
        self.assertEqual(1, len(data['chunks']))
        self.assertIn(para, data['chunks'][0]['content'])
        self.assertEqual(2, data['chunks'][0]['content'].count(para))

    def test_code_fence_not_split_and_commands_extracted(self):
        code = ('```text\n<R1>system-view\n[R1]sysname R1\n'
                '[R1]interface GigabitEthernet0/0/0\n'
                '[R1-GigabitEthernet0/0/0]ip address 10.0.0.1 255.255.255.0\n```\n')
        data = run(code)
        self.assertEqual(1, len(data['chunks']))
        chunk = data['chunks'][0]
        self.assertEqual('configuration', chunk['type'])
        self.assertEqual('R1', chunk['deviceId'])
        self.assertEqual(5, chunk['blockId'])
        self.assertIn('ip address 10.0.0.1 255.255.255.0', chunk['commands'])
        self.assertNotIn('sysname R1', chunk['commands'][0])

    def test_table_kept_as_single_chunk(self):
        table = '| 设备 | 接口 |\n|---|---|\n| R1 | GE0/0/0 |\n\n'
        data = run(table)
        tables = [c for c in data['chunks'] if c['type'] == 'table']
        self.assertEqual(1, len(tables))
        self.assertIn('| R1 | GE0/0/0 |', tables[0]['content'])

    def test_overlong_prose_splits_by_sentence(self):
        long_line = '这是一段很长的说明文字。' * 60
        data = run(long_line + '\n\n')
        self.assertGreaterEqual(len(data['chunks']), 2)
        for chunk in data['chunks']:
            self.assertLessEqual(chunk['charLen'], 590)

    def test_long_section_recursive_split_with_overlap(self):
        long_line = '第一句说明。第二句说明。' * 100
        data = run(long_line + '\n\n')
        self.assertGreaterEqual(len(data['chunks']), 2)
        for chunk in data['chunks']:
            self.assertLessEqual(chunk['charLen'], 590)
        # 除首块外，后续块应以省略号 + 上一块尾部作为重叠上下文。
        for chunk in data['chunks'][1:]:
            self.assertTrue(chunk['content'].startswith('…'))
        self.assertEqual(len(data['chunks']) - 1, data['stats']['overlapped'])

    def test_fixed_window_fallback_for_unpunctuated_line(self):
        data = run('A' * 1200 + '\n\n')
        self.assertGreaterEqual(len(data['chunks']), 3)
        for chunk in data['chunks']:
            self.assertLessEqual(chunk['charLen'], 590)
        self.assertGreaterEqual(data['stats']['recursive'], 1)

    def test_heading_path_prefix(self):
        data = run('#### （一）配置详解\n\n这是一段足够长的说明文字，用来触发独立成块并携带标题链前缀，便于脱离上下文后仍可读懂。\n\n')
        chunk = data['chunks'][0]
        self.assertEqual(['关卡一  基础配置', '（一）配置详解'], chunk['headingPath'])
        self.assertTrue(chunk['content'].startswith('【p01-l01 / 关卡一  基础配置 / （一）配置详解】'))

    def test_short_roots_have_no_prefix(self):
        data = run('这段说明只有关卡标题、没有小节标题，因此不拼接标题链前缀，避免无信息增量。\n\n')
        self.assertFalse(data['chunks'][0]['content'].startswith('【'))

    def test_chunks_stay_inside_their_level(self):
        body = ('段落内容足够长，能够单独成块并留在当前关卡之内。段落内容足够长，能够单独成块并留在当前关卡之内。\n\n'
                '<a id="project-01-level-02"></a>\n### 关卡二  另一个关卡\n<!-- 原文正文块 6 -->\n'
                '第二关的段落同样足够长，用来确认不会跨关卡泄漏内容。第二关的段落同样足够长，用来确认不会跨关卡泄漏。\n\n')
        data = run(body)
        self.assertEqual({'p01-l01', 'p01-l02'}, {c['levelId'] for c in data['chunks']})
        for chunk in data['chunks']:
            self.assertTrue(chunk['id'].startswith(chunk['levelId']))

    def test_ids_are_reproducible(self):
        body = '重复构建应得到完全相同的块 ID 与内容，便于回归与 diff。重复构建应得到完全相同的块 ID 与内容。\n\n'
        self.assertEqual(run(body), run(body))


if __name__ == '__main__':
    unittest.main()
