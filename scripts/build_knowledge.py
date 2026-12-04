"""Build an image-free, scoped retrieval release from curated lab Markdown.

切分由 kb/chunk.py 完成（semantic-section-v3）；本文件负责编排、命令/设备解析、
向量化与产物落盘。默认写入 knowledge/v2，v1 保持不动以便回滚。
"""
import argparse
import hashlib
import json
import re
import statistics
import sys
import time
import urllib.request
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from kb.chunk import chunk_document  # noqa: E402

ROOT = Path(__file__).resolve().parents[1]
PROMPT = re.compile(r'^\s*(?:<([^>]+)>|\[([^\]]+)\])\s*(.+)$')
ROLE = re.compile(r'\b(?:R\d+|S\d+|SW\d+|LSW\d+)\b', re.I)
INTERFACE = re.compile(r'\b(GigabitEthernet|Ethernet|Eth-Trunk|LoopBack|Vlanif|GE|Eth|g|e)\s*(\d+(?:/\d+){0,2})', re.I)
CONFLICT_LEVELS = ('p01-l01', 'p06-l02')
VERIFIED_LEVELS = ('p03-l01',)


def canonical_interface(kind, number):
    names = {'g': 'GigabitEthernet', 'ge': 'GigabitEthernet', 'gigabitethernet': 'GigabitEthernet',
             'e': 'Ethernet', 'eth': 'Ethernet', 'ethernet': 'Ethernet', 'eth-trunk': 'Eth-Trunk',
             'loopback': 'LoopBack', 'vlanif': 'Vlanif'}
    return names[kind.lower()] + number


def parse_structure(path):
    """从原文解析关卡、命令步骤与设备接口；切分交给 kb/chunk.py。"""
    text = path.read_text(encoding='utf-8')
    levels, steps = [], []
    current = None
    device = 'S1'
    in_code = False

    for line_number, line in enumerate(text.splitlines(), 1):
        anchor = re.match(r'<a id="project-(\d+)-level-(\d+)"></a>', line)
        if anchor:
            current = dict(id='p{0:02d}-l{1:02d}'.format(int(anchor[1]), int(anchor[2])),
                           title='', projectId='p{0:02d}'.format(int(anchor[1])),
                           devices=[], stepCount=0, chunkCount=0, issues=[])
            levels.append(current)
            device = 'S1'
            continue
        if not current:
            continue
        if line.startswith('### '):
            current['title'] = line[4:]
            continue
        if line.startswith('```'):
            in_code = not in_code
            continue
        if not in_code and (line.startswith('## 项目') or line.startswith('<a id="project-')):
            current = None
            continue
        label = re.match(r'^\s*((?:R|S|SW|LSW)\d+)\s*[：:]?\s*$', line, re.I)
        if label:
            device = label[1].upper()
        match = PROMPT.match(line) if in_code else None
        if match:
            host = (match[1] or match[2]).split('-')[0].strip()
            if ROLE.fullmatch(host) and host.upper() != device:
                device = host.upper()
            command = match[3].split('//')[0].strip()
            if command and not re.match(r'^\d', command):
                context = (match[2] or '').partition('-')[2].strip()
                view = 'USER' if match[1] else ('SYSTEM' if not context else 'INTERFACE' if INTERFACE.fullmatch(context) else 'OTHER')
                steps.append(dict(id='{0}-s{1:04d}'.format(current['id'], current['stepCount'] + 1),
                                  levelId=current['id'], deviceId=device,
                                  order=current['stepCount'] + 1, command=command, raw=line,
                                  requiredView=view, context=context,
                                  reviewStatus='verified' if current['id'] == 'p03-l01' and 'routing-table' not in command
                                  else 'conflict' if current['id'] == 'p06-l02' else 'unreviewed',
                                  source='{0}:{1}'.format(path.name, line_number), chunkId=''))
                current['stepCount'] += 1
                entry = next((d for d in current['devices'] if d['id'] == device), None)
                if entry is None:
                    entry = dict(id=device, name='HUAWEI', kind='router' if device.startswith('R') else 'switch', interfaces=[])
                    current['devices'].append(entry)
                for interface in INTERFACE.finditer(line):
                    ident = canonical_interface(*interface.groups())
                    if ident not in entry['interfaces']:
                        entry['interfaces'].append(ident)
        if line.startswith(('资料核对：', '资料缺口：')):
            current['issues'].append(line)
    return text, levels, steps


def attach_chunks(levels, steps, chunks):
    """建立 step → chunk 关联：优先同父块同设备，其次同设备，最后设备无关块。"""
    for level in levels:
        scoped = [c for c in chunks if c['levelId'] == level['id']]
        level['chunkCount'] = len(scoped)
        if not level['devices']:
            level['issues'].append('文字中没有可确认的设备配置；当前仅提供资料。')
        if level['id'] != 'p03-l01':
            level['issues'].append('教材资料已导入；命令条目尚未逐项核验，复杂协议效果不代表已支持。')
        for step in (s for s in steps if s['levelId'] == level['id']):
            hits = [c for c in scoped if step['command'] in c['commands']]
            hit = next((c for c in hits if c['deviceId'] == step['deviceId']), None) \
                or next((c for c in hits if not c['deviceId']), None) \
                or (hits[0] if hits else None)
            step['chunkId'] = hit['id'] if hit else ''
        level['topologyStatus'] = 'incomplete'
        level['contentStatus'] = 'partial' if level['issues'] else 'unreviewed'
        level['behaviorStatus'] = 'unsupported'
        level['passable'] = False
        level['requiredTaskIds'] = [s['id'] for s in steps if s['levelId'] == level['id']]


def local_hash_vector(value, dimension=128):
    out = []
    for i in range(dimension):
        digest = hashlib.sha256(('local-hash-v1:{0}:'.format(i).encode() + value.encode('utf-8'))).digest()
        out.append((digest[0] / 127.5) - 1.0)
    norm = sum(x * x for x in out) ** 0.5 or 1.0
    return [round(x / norm, 8) for x in out]


def embedding_config():
    """读取本地 embedding 配置；缺 key/地址/模型时返回 None 并回退本地向量。"""
    path = ROOT / 'config/ai.local.yml'
    if not path.exists():
        return None
    text = path.read_text(encoding='utf-8')
    if 'embedding:' not in text:
        return None
    block = text.split('embedding:', 1)[1]

    def value(name):
        match = re.search(r'^\s*' + name + r':\s*(\S+)', block, re.M)
        return match.group(1) if match else None

    if (value('enabled') or 'true').lower() == 'false':
        return None
    base, model, key, dimension = value('base-url'), value('model'), value('api-key'), value('dimension')
    if not (base and model and key and dimension):
        return None
    return dict(base=base.rstrip('/'), model=model, key=key, dimension=int(dimension))


def embed_batch(texts, config):
    body = json.dumps(dict(model=config['model'], input=texts)).encode('utf-8')
    request = urllib.request.Request(
        config['base'] + '/embeddings', data=body,
        headers=dict([('Content-Type', 'application/json'), ('Authorization', 'Bearer ' + config['key'])]))
    last = None
    for attempt in range(3):
        try:
            with urllib.request.urlopen(request, timeout=30) as response:
                payload = json.loads(response.read())
            vectors = [item['embedding'] for item in payload['data']]
            if len(vectors) != len(texts):
                raise ValueError('embedding count mismatch')
            for vector in vectors:
                if len(vector) != config['dimension']:
                    raise ValueError('embedding dimension mismatch')
            return vectors
        except Exception as ex:  # 网络抖动/限流时重试，最终失败则明确报错，避免发布假向量
            last = ex
            time.sleep(1.5 * (attempt + 1))
    raise SystemExit('远程 embedding 失败：{0}'.format(last))


def build_vectors(chunks, config, cache_path, use_remote):
    if not use_remote or not config:
        dim = 128
        return ([dict(id=c['id'], values=local_hash_vector(c['content'], dim),
                      contentHash=hashlib.sha256(c['content'].encode('utf-8')).hexdigest(),
                      provider='local-hash-v1', model='local-hash-v1') for c in chunks],
                dict(provider='local-hash-v1', model='local-hash-v1', dimension=dim, templateVersion='retrieval-v2'))

    cache = {}
    if cache_path.exists():
        cache = json.loads(cache_path.read_text(encoding='utf-8'))
    namespace = '{0}:{1}'.format(config['model'], config['dimension'])
    pending, missing = [], []
    for chunk in chunks:
        digest = hashlib.sha256(chunk['content'].encode('utf-8')).hexdigest()
        key = namespace + ':' + digest
        if key in cache:
            pending.append((chunk, digest, cache[key]))
        else:
            missing.append((chunk, digest))
    for start in range(0, len(missing), 10):
        batch = missing[start:start + 10]
        vectors = embed_batch([c['content'] for c, _ in batch], config)
        for (chunk, digest), vector in zip(batch, vectors):
            vector = [round(float(v), 8) for v in vector]
            cache[namespace + ':' + digest] = vector
            pending.append((chunk, digest, vector))
        print('  embedding {0}/{1}'.format(min(start + 10, len(missing)), len(missing)))
    cache_path.parent.mkdir(parents=True, exist_ok=True)
    cache_path.write_text(json.dumps(cache), encoding='utf-8')
    pending.sort(key=lambda item: item[0]['id'])
    vectors = [dict(id=chunk['id'], values=vector, contentHash=digest,
                    provider=config['model'], model=config['model'])
               for chunk, digest, vector in pending]
    return vectors, dict(provider=config['model'], model=config['model'],
                         dimension=config['dimension'], templateVersion='retrieval-v2')


def build_report(levels, steps, chunks, embedding, stats):
    lengths = sorted(c['charLen'] for c in chunks)

    def percentile(p):
        if not lengths:
            return 0
        return lengths[min(len(lengths) - 1, int(len(lengths) * p))]

    coverage = {}
    for level in levels:
        scoped = [s for s in steps if s['levelId'] == level['id']]
        covered = [s for s in scoped if s['chunkId']]
        coverage[level['id']] = dict(steps=len(scoped), covered=len(covered),
                                     ratio=round(len(covered) / len(scoped), 4) if scoped else 1.0)
    buckets = dict(under40=sum(1 for n in lengths if n < 40), b40to100=sum(1 for n in lengths if 40 <= n < 100),
                   b100to300=sum(1 for n in lengths if 100 <= n < 300),
                   b300to500=sum(1 for n in lengths if 300 <= n < 500), over500=sum(1 for n in lengths if n >= 500))
    return dict(chunkerVersion='semantic-section-v3', chunkCount=len(chunks),
                meanLength=round(statistics.mean(lengths), 1) if lengths else 0,
                p50=percentile(0.5), p95=percentile(0.95), maxLength=lengths[-1] if lengths else 0,
                distribution=buckets, dropped=stats.get('dropped', 0), short=stats.get('short', 0),
                types={t: sum(1 for c in chunks if c['type'] == t) for t in sorted({c['type'] for c in chunks})},
                reviewStatus={s: sum(1 for c in chunks if c['reviewStatus'] == s)
                              for s in sorted({c['reviewStatus'] for c in chunks})},
                stepCoverage=coverage, embedding=embedding)


def build(path, use_remote=True, cache_path=None):
    text, levels, steps = parse_structure(path)
    data = chunk_document(text, path.name, conflict_levels=CONFLICT_LEVELS, verified_levels=VERIFIED_LEVELS)
    chunks = data['chunks']
    attach_chunks(levels, steps, chunks)

    topology = []
    for level in levels:
        nodes = [dict(id=d['id'], role=d['kind'], name=d['name'], interfaces=d['interfaces'])
                 for d in level['devices']]
        topology.append(dict(id=level['id'] + '-topology-01', levelId=level['id'], version='1',
                             status='incomplete', nodes=nodes, edges=[], invariants=[],
                             sourceRefs=[path.name]))

    tasks, command_specs = [], []
    for step in steps:
        task_id = step['id'] + '-task'
        tasks.append(dict(id=task_id, levelId=step['levelId'], actionId=step['id'], title=step['command'],
                          order=step['order'], prerequisiteIds=[], status='unreviewed',
                          topologyId=step['levelId'] + '-topology-01'))
        command_specs.append(dict(id=step['id'] + '-spec', actionId=step['id'], taskId=task_id,
                                  levelId=step['levelId'], deviceId=step['deviceId'], command=step['command'],
                                  requiredView=step['requiredView'], prerequisiteIds=[], effects=[],
                                  executionSupport='unsupported', reviewStatus=step['reviewStatus']))

    config = embedding_config() if use_remote else None
    vectors, embedding = build_vectors(
        chunks, config, cache_path or (ROOT / 'scripts/.embedding-cache.json'), use_remote)
    report = build_report(levels, steps, chunks, embedding, data['stats'])
    return dict(levels=levels, steps=steps, chunks=chunks, topology=topology, tasks=tasks,
                commandSpecs=command_specs, vectors=vectors, embedding=embedding, report=report)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--check', action='store_true')
    parser.add_argument('--release', default='v2')
    parser.add_argument('--no-embed', action='store_true', help='跳过远程向量化，回退本地哈希向量')
    args = parser.parse_args()

    source = ROOT / 'docs/knowledge-base/虚拟仿真实验知识库.md'
    data = build(source, use_remote=not args.no_embed)
    dest = ROOT / 'backend/src/main/resources/knowledge' / args.release
    files = {'levels.json': json.dumps(data['levels'], ensure_ascii=False, indent=2) + '\n'}
    for key, kind in (('steps', 'steps'), ('chunks', 'chunks'), ('topology', 'topology'), ('tasks', 'tasks'),
                      ('command-specs', 'commandSpecs'), ('vectors', 'vectors')):
        files[key + '.jsonl'] = ''.join(json.dumps(x, ensure_ascii=False, separators=(',', ':')) + '\n'
                                        for x in data[kind])
    source_hash = hashlib.sha256(source.read_bytes()).hexdigest()
    manifest = dict(version='text-{0}-{1}'.format(args.release, source_hash[:10]), sourceSha256=source_hash,
                    schemaVersion='topology-task-rag-v1', chunkerVersion='semantic-section-v3',
                    embedding=data['embedding'],
                    files={name: hashlib.sha256(value.encode()).hexdigest() for name, value in files.items()})
    files['manifest.json'] = json.dumps(manifest, ensure_ascii=False, indent=2) + '\n'
    files['chunks.report.json'] = json.dumps(data['report'], ensure_ascii=False, indent=2) + '\n'

    dest.mkdir(parents=True, exist_ok=True)
    for name, content in files.items():
        target = dest / name
        if args.check:
            if not target.exists() or target.read_text(encoding='utf-8') != content:
                raise SystemExit('Stale release: ' + name)
        else:
            target.write_bytes(content.encode('utf-8'))
    print(json.dumps(dict(release=args.release, **data['report']), ensure_ascii=False, indent=2))


if __name__ == '__main__':
    main()
