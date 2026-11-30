"""Build an image-free, scoped retrieval release from curated lab Markdown."""
import argparse
import hashlib
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PROMPT = re.compile(r'^\s*(?:<([^>]+)>|\[([^\]]+)\])\s*(.+)$')
ROLE = re.compile(r'\b(?:R\d+|S\d+|SW\d+|LSW\d+)\b', re.I)
INTERFACE = re.compile(r'\b(GigabitEthernet|Ethernet|Eth-Trunk|LoopBack|Vlanif|GE|Eth|g|e)\s*(\d+(?:/\d+){0,2})', re.I)


def canonical_interface(kind, number):
    names = {'g': 'GigabitEthernet', 'ge': 'GigabitEthernet', 'gigabitethernet': 'GigabitEthernet',
             'e': 'Ethernet', 'eth': 'Ethernet', 'ethernet': 'Ethernet', 'eth-trunk': 'Eth-Trunk',
             'loopback': 'LoopBack', 'vlanif': 'Vlanif'}
    return names[kind.lower()] + number


def build(path):
    text = path.read_text(encoding='utf-8')
    levels, steps, chunks = [], [], []
    current = None
    device = 'S1'
    source = ''
    in_code = False
    pending = []
    pending_start = 0
    table = ''

    def flush():
        nonlocal pending
        if not current or not pending:
            pending = []
            return
        content = '\n'.join(pending).strip()
        if content:
            chunk_id = f'{current["id"]}-c{len(chunks)+1:04}'
            matches = []
            for line in pending:
                m = PROMPT.match(line)
                if m:
                    cmd = m[3].split('//')[0].strip()
                    if cmd and not re.match(r'^\d', cmd): matches.append(cmd)
            status = 'conflict' if current['id'] in ('p01-l01', 'p06-l02') else 'unreviewed'
            # Static route configuration transcript inspected against the original source.
            if current['id'] == 'p03-l01' and matches and not any('routing-table' in m for m in matches): status = 'verified'
            chunks.append(dict(id=chunk_id, levelId=current['id'], deviceId=device if in_code else '',
                               type='configuration' if matches else ('output_sample' if in_code else 'concept'),
                               content=content, reviewStatus=status, source=f'{path.name}:{pending_start} {table}',
                               commands=matches, entities=list(dict.fromkeys(re.findall(r'\b(?:\d{1,3}\.){3}\d{1,3}\b', content)))))
        pending = []

    for line_number, line in enumerate(text.splitlines(), 1):
        anchor = re.match(r'<a id="project-(\d+)-level-(\d+)"></a>', line)
        if anchor:
            flush()
            current = dict(id=f'p{anchor[1]}-l{anchor[2]}', title='', projectId=f'p{anchor[1]}', devices=[], stepCount=0, chunkCount=0, issues=[])
            levels.append(current)
            device, table = 'S1', ''
            continue
        if not current: continue
        if line.startswith('### '):
            current['title'] = line[4:]; continue
        if line.startswith('<!--'):
            flush(); table = line[4:-3].strip(); continue
        if line.startswith('```'):
            flush(); in_code = not in_code; continue
        if not in_code and (line.startswith('## 项目') or line.startswith('<a id="project-')):
            flush(); current = None; continue
        label = re.match(r'^\s*((?:R|S|SW|LSW)\d+)\s*[：:]?\s*$', line, re.I)
        if label:
            flush(); device=label[1].upper()
        m = PROMPT.match(line) if in_code else None
        if m:
            host = (m[1] or m[2]).split('-')[0].strip()
            if ROLE.fullmatch(host) and host.upper() != device:
                flush(); device=host.upper()
            command=m[3].split('//')[0].strip()
            if command and not re.match(r'^\d', command):
                context = (m[2] or '').partition('-')[2].strip()
                view = 'USER' if m[1] else ('SYSTEM' if not context else 'INTERFACE' if INTERFACE.fullmatch(context) else 'OTHER')
                steps.append(dict(id=f'{current["id"]}-s{current["stepCount"]+1:04}', levelId=current['id'], deviceId=device,
                                  order=current['stepCount']+1,command=command,raw=line,requiredView=view,context=context,
                                  reviewStatus='verified' if current['id']=='p03-l01' and 'routing-table' not in command else 'conflict' if current['id']=='p06-l02' else 'unreviewed',
                                  source=f'{path.name}:{line_number} {table}',chunkId=''))
                current['stepCount']+=1
                d=next((d for d in current['devices'] if d['id']==device),None)
                if d is None:
                    d=dict(id=device,name='HUAWEI',kind='router' if device.startswith('R') else 'switch',interfaces=[])
                    current['devices'].append(d)
                for interface in INTERFACE.finditer(line):
                    ident=canonical_interface(*interface.groups())
                    if ident not in d['interfaces']: d['interfaces'].append(ident)
        if not line.strip():
            if not in_code: flush()
            elif pending: pending.append('')
            continue
        if line.startswith(('资料核对：','资料缺口：')): current['issues'].append(line)
        if not line.startswith(('<a ', '- [', '  - [')):
            if not pending: pending_start=line_number
            pending.append(line.lstrip('# ') if not in_code else line)
        if not in_code and sum(map(len,pending))>1200: flush()
    flush()
    for level in levels:
        scoped=[c for c in chunks if c['levelId']==level['id']]
        level['chunkCount']=len(scoped)
        if not level['devices']: level['issues'].append('文字中没有可确认的设备配置；当前仅提供资料。')
        if level['id']!='p03-l01': level['issues'].append('教材资料已导入；命令条目尚未逐项核验，复杂协议效果不代表已支持。')
        for step in (s for s in steps if s['levelId']==level['id']):
            hit=next((c for c in scoped if c['deviceId']==step['deviceId'] and step['command'] in c['commands']),None)
            step['chunkId']=hit['id'] if hit else ''
        # 首版只把资料完整度发布出来；拓扑和行为尚未逐关卡核验，因此不可通关。
        level['topologyStatus'] = 'incomplete'
        level['contentStatus'] = 'partial' if level['issues'] else 'unreviewed'
        level['behaviorStatus'] = 'unsupported'
        level['passable'] = False
        level['requiredTaskIds'] = [s['id'] for s in steps if s['levelId'] == level['id']]

    topology = []
    for level in levels:
        nodes = [{'id': d['id'], 'role': d['kind'], 'name': d['name'],
                  'interfaces': d['interfaces']} for d in level['devices']]
        topology.append({'id': level['id'] + '-topology-01', 'levelId': level['id'],
                         'version': '1', 'status': 'incomplete', 'nodes': nodes,
                         'edges': [], 'invariants': [], 'sourceRefs': [path.name]})

    tasks, command_specs = [], []
    for step in steps:
        task_id = step['id'] + '-task'
        tasks.append({'id': task_id, 'levelId': step['levelId'], 'actionId': step['id'],
                      'title': step['command'], 'order': step['order'],
                      # 文档排版顺序不是硬依赖；只有人工核验的任务关系才可写入这里。
                      'prerequisiteIds': [],
                      'status': 'unreviewed', 'topologyId': step['levelId'] + '-topology-01'})
        command_specs.append({'id': step['id'] + '-spec', 'actionId': step['id'],
                              'taskId': task_id, 'levelId': step['levelId'],
                              'deviceId': step['deviceId'], 'command': step['command'],
                              'requiredView': step['requiredView'],
                              'prerequisiteIds': [],
                              'effects': [], 'executionSupport': 'unsupported',
                              'reviewStatus': step['reviewStatus']})

    def vectorize(value, dimension=128):
        # 可重复的离线基线向量；生产环境替换 provider/model 即可重建发布物。
        out = []
        for i in range(dimension):
            digest = hashlib.sha256((f'local-hash-v1:{i}:'.encode() + value.encode('utf-8'))).digest()
            out.append((digest[0] / 127.5) - 1.0)
        norm = sum(x * x for x in out) ** 0.5 or 1.0
        return [round(x / norm, 8) for x in out]

    vectors = [{'id': c['id'], 'values': vectorize(c['content'] + ' ' + ' '.join(c['commands']), 128),
                'contentHash': hashlib.sha256(c['content'].encode('utf-8')).hexdigest(),
                'provider': 'local-hash-v1', 'model': 'local-hash-v1'} for c in chunks]
    return dict(levels=levels,steps=steps,chunks=chunks,topology=topology,tasks=tasks,
                commandSpecs=command_specs,vectors=vectors)


def main():
    parser=argparse.ArgumentParser(); parser.add_argument('--check',action='store_true'); args=parser.parse_args()
    source=ROOT/'docs/knowledge-base/虚拟仿真实验知识库.md'
    data=build(source); dest=ROOT/'backend/src/main/resources/knowledge/v1'
    files={'levels.json':json.dumps(data['levels'],ensure_ascii=False,indent=2)+'\n'}
    for key, kind in (('steps','steps'),('chunks','chunks'),('topology','topology'),('tasks','tasks'),('command-specs','commandSpecs'),('vectors','vectors')):
        files[key+'.jsonl']=''.join(json.dumps(x,ensure_ascii=False,separators=(',',':'))+'\n' for x in data[kind])
    source_hash=hashlib.sha256(source.read_bytes()).hexdigest()
    manifest=dict(version='text-v1-'+source_hash[:10],sourceSha256=source_hash,
                  schemaVersion='topology-task-rag-v1', chunkerVersion='semantic-task-v1',
                  embedding={'provider':'local-hash-v1','model':'local-hash-v1','dimension':128,'templateVersion':'retrieval-v1'},
                  files={name:hashlib.sha256(value.encode()).hexdigest() for name,value in files.items()})
    files['manifest.json']=json.dumps(manifest,ensure_ascii=False,indent=2)+'\n'
    dest.mkdir(parents=True,exist_ok=True)
    for name,content in files.items():
        p=dest/name
        if args.check:
            if p.read_text(encoding='utf-8')!=content: raise SystemExit(f'Stale release: {name}')
        else: p.write_bytes(content.encode('utf-8'))
    print({key:len(value) for key,value in data.items()})

if __name__=='__main__': main()
