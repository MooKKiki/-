import unittest
from pathlib import Path
from build_knowledge import build

class KnowledgeBuildTest(unittest.TestCase):
    def test_scope_sources_and_sequence(self):
        data = build(Path(__file__).resolve().parents[1] / 'docs/knowledge-base/虚拟仿真实验知识库.md')
        self.assertEqual(18, len(data['levels']))
        steps = [s for s in data['steps'] if s['levelId'] == 'p03-l01']
        self.assertEqual(['R1', 'R2', 'R3'], list(dict.fromkeys(s['deviceId'] for s in steps)))
        self.assertTrue(any(s['command'] == 'ip address 192.168.1.254 255.255.255.0' and s['deviceId'] == 'R1' for s in steps))
        self.assertFalse(any('Direct' in s['command'] or 'Enter system view' in s['command'] for s in data['steps']))
        self.assertTrue(all(s['source'] and s['chunkId'] for s in data['steps']))
        self.assertEqual(len(data['steps']), len({s['id'] for s in data['steps']}))
        self.assertFalse(any('拓展阅读' in c['content'] for c in data['chunks']))
        self.assertTrue(all(c['reviewStatus'] != 'verified' for c in data['chunks'] if c['levelId'] == 'p06-l02'))

if __name__ == '__main__': unittest.main()
