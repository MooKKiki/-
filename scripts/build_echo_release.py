#!/usr/bin/env python3
"""构建 HCNA 全文检索发布物 knowledge/hcna。

检索语料使用《HCNA-eNSP实验手册.md》的完整切片与向量；关卡、步骤、拓扑、
任务和命令规格沿用 v2 发布物的结构元数据，保证终端与关卡目录仍可工作。
"""
import hashlib
import json
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'scripts'))
from build_echo_chunks import chunks_from_manual  # noqa: E402
from build_knowledge import build_vectors, embedding_config  # noqa: E402

SOURCE = ROOT / 'docs/hcna-enp-manual/HCNA-eNSP实验手册.md'
META = ROOT / 'backend/src/main/resources/knowledge/v2'
DEST = ROOT / 'backend/src/main/resources/knowledge/hcna'
META_FILES = ('levels.json', 'steps.jsonl', 'topology.jsonl', 'tasks.jsonl', 'command-specs.jsonl')


def main():
    chunks = chunks_from_manual(SOURCE)
    config = embedding_config()
    if not config:
        raise SystemExit('缺少 embedding 配置，全文检索发布物需要与 manifest 一致的远程向量')
    vectors, embedding = build_vectors(chunks, config, ROOT / 'scripts/.embedding-cache.json', True)

    files = {name: (META / name).read_text(encoding='utf-8') for name in META_FILES}
    files['chunks.jsonl'] = ''.join(
        json.dumps(chunk, ensure_ascii=False, separators=(',', ':')) + '\n' for chunk in chunks)
    files['vectors.jsonl'] = ''.join(
        json.dumps(vector, ensure_ascii=False, separators=(',', ':')) + '\n' for vector in vectors)

    source_hash = hashlib.sha256(SOURCE.read_bytes()).hexdigest()
    manifest = dict(version='manual-' + source_hash[:10], sourceSha256=source_hash,
                    sources={SOURCE.name: source_hash},
                    schemaVersion='topology-task-rag-v1', chunkerVersion='semantic-section-v3',
                    embedding=embedding,
                    files={name: hashlib.sha256(text.encode('utf-8')).hexdigest()
                           for name, text in files.items()})
    files['manifest.json'] = json.dumps(manifest, ensure_ascii=False, indent=2) + '\n'

    sizes = sorted(chunk['charLen'] for chunk in chunks)
    files['chunks.report.json'] = json.dumps(dict(
        chunkerVersion='semantic-section-v3', chunkCount=len(chunks),
        meanLength=round(sum(sizes) / len(sizes), 1), maxLength=sizes[-1],
        distribution=dict(under40=sum(1 for n in sizes if n < 40),
                          b40to100=sum(1 for n in sizes if 40 <= n < 100),
                          b100to300=sum(1 for n in sizes if 100 <= n < 300),
                          b300to500=sum(1 for n in sizes if 300 <= n < 500),
                          over500=sum(1 for n in sizes if n >= 500)),
        types=dict(Counter(chunk['type'] for chunk in chunks)),
        reviewStatus=dict(Counter(chunk['reviewStatus'] for chunk in chunks)),
        commands=sum(1 for chunk in chunks if chunk['commands']), embedding=embedding,
    ), ensure_ascii=False, indent=2) + '\n'

    DEST.mkdir(parents=True, exist_ok=True)
    for name, text in files.items():
        (DEST / name).write_bytes(text.encode('utf-8'))
    print('release ->', DEST)
    print('chunks={0} vectors={1} dimension={2}'.format(len(chunks), len(vectors), embedding['dimension']))


if __name__ == '__main__':
    main()
