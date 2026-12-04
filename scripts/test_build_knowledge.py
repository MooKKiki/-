import unittest
from pathlib import Path
from build_knowledge import build

class KnowledgeBuildTest(unittest.TestCase):
    def test_scope_sources_and_sequence(self):
        data = build(Path(__file__).resolve().parents[1] / 'docs/knowledge-base/虚拟仿真实验知识库.md', use_remote=False)
        self.assertEqual(18, len(data['levels']))
        steps = [s for s in data['steps'] if s['levelId'] == 'p03-l01']
        self.assertEqual(['R1', 'R2', 'R3'], list(dict.fromkeys(s['deviceId'] for s in steps)))
        self.assertTrue(any(s['command'] == 'ip address 192.168.1.254 255.255.255.0' and s['deviceId'] == 'R1' for s in steps))
        self.assertFalse(any('Direct' in s['command'] or 'Enter system view' in s['command'] for s in data['steps']))
        self.assertTrue(all(s['source'] and s['chunkId'] for s in data['steps']))
        self.assertEqual(len(data['steps']), len({s['id'] for s in data['steps']}))
        self.assertFalse(any('拓展阅读' in c['content'] for c in data['chunks']))
        self.assertTrue(all(c['reviewStatus'] != 'verified' for c in data['chunks'] if c['levelId'] == 'p06-l02'))
        self.assertTrue(all('passable' in level and 'topologyStatus' in level for level in data['levels']))
        self.assertEqual({level['id'] for level in data['levels']}, {item['levelId'] for item in data['topology']})
        self.assertTrue(all('nodes' in item and 'edges' in item and item['status'] == 'incomplete' for item in data['topology']))
        self.assertEqual(len(data['steps']), len(data['tasks']))
        self.assertTrue(all(task['actionId'] == step['id'] for task, step in zip(data['tasks'], data['steps'])))
        self.assertEqual(len(data['steps']), len(data['commandSpecs']))
        self.assertTrue(all(spec['executionSupport'] == 'unsupported' for spec in data['commandSpecs']))
        self.assertEqual(data['embedding']['dimension'], len(data['vectors'][0]['values']))
        self.assertTrue(all(abs(v) <= 1 for vector in data['vectors'] for v in vector['values']))
        self.assertEqual(len(data['chunks']), len(data['vectors']))
        self.assertTrue(all(c['parentId'] and c['charLen'] == len(c['content']) for c in data['chunks']))
        self.assertTrue(all(c['headingPath'] != [] for c in data['chunks']))
        self.assertEqual('semantic-section-v3', data['report']['chunkerVersion'])

if __name__ == '__main__': unittest.main()
