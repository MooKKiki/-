package com.hmlab.ensp.workbench;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.assertj.core.api.Assertions.*;

/** 发布物严格加载测试：manifest 文件集合与哈希、拓扑/任务/命令规格/向量记录、关卡新字段与余弦召回。 */
class KnowledgeCatalogTest {
    private static KnowledgeCatalog catalog;

    @BeforeAll static void build() {
        catalog = new KnowledgeCatalog(new ObjectMapper());
    }

    @Test void loadsVersionedReleaseWithStructuredCollections() {
        assertThat(catalog.version()).isNotBlank();
        assertThat(catalog.levels()).hasSize(18);
        assertThat(catalog.topologies()).hasSize(18); // 首版每关卡一份拓扑快照
        assertThat(catalog.tasks()).hasSameSizeAs(catalog.steps());
        assertThat(catalog.commandSpecs()).hasSameSizeAs(catalog.steps());
        assertThat(catalog.chunks()).isNotEmpty();
    }

    /** 关卡状态字段：topologyStatus/contentStatus/behaviorStatus/passable 与 issues 均已发布。 */
    @Test void levelsCarryPassabilityAndStatusFields() {
        for (var level : catalog.levels()) {
            assertThat(level.topologyStatus()).isNotBlank();
            assertThat(level.contentStatus()).isNotBlank();
            assertThat(level.behaviorStatus()).isNotBlank();
            assertThat(level.issues()).isNotNull();
            assertThat(level.requiredTaskIds()).isNotNull();
        }
        assertThat(catalog.levels()).anyMatch(l -> !l.passable());
    }

    @Test void topologyTaskAndSpecRecordsLinkBackToLevels() {
        var levelIds = catalog.levels().stream().map(KnowledgeCatalog.Level::id).collect(java.util.stream.Collectors.toSet());
        assertThat(catalog.topologies()).allMatch(t -> levelIds.contains(t.levelId())
            && t.nodes() != null && t.edges() != null && t.sourceRefs() != null);
        assertThat(catalog.tasks()).allMatch(t -> levelIds.contains(t.levelId()));
        assertThat(catalog.commandSpecs()).allMatch(s -> levelIds.contains(s.levelId()) && !s.actionId().isBlank());
    }

    /** 向量发布物：维度 128、与 chunk 一一对应；对同一文本做余弦应命中自身。 */
    @Test void vectorStoreServesHashEmbeddingsConsistentWithRelease() {
        assertThat(catalog.vectorStore().available()).isTrue();
        var chunk = catalog.chunks().getFirst();
        String retrievalText = chunk.content() + " " + String.join(" ", chunk.commands());
        var hits = catalog.vectorStore().search(retrievalText, Set.of(chunk.id()), 5);
        assertThat(hits).hasSize(1);
        assertThat(hits.getFirst().id()).isEqualTo(chunk.id());
        assertThat(hits.getFirst().score()).isCloseTo(1.0, org.assertj.core.data.Offset.offset(1e-6));
    }

    /** v2 语义切分发布物：1024 维真实向量、父子块字段齐全、标题链前缀可读。 */
    @Test void loadsSemanticV2ReleaseWithParentChunks() {
        var v2 = new KnowledgeCatalog(new ObjectMapper(), "v2");
        assertThat(v2.release()).isEqualTo("v2");
        assertThat(v2.embedding().provider()).isEqualTo("text-embedding-v4");
        assertThat(v2.embedding().dimension()).isEqualTo(1024);
        assertThat(v2.chunks()).hasSizeBetween(180, 280);
        assertThat(v2.chunks()).allMatch(c -> c.parentId() != null && !c.parentId().isBlank());
        assertThat(v2.chunks()).allMatch(c -> c.headingPath() != null && !c.headingPath().isEmpty());
        assertThat(v2.chunks()).allMatch(c -> c.charLen() != null && c.charLen() == c.content().length());
        assertThat(v2.chunks()).allMatch(c -> !c.content().startsWith("【")
            || c.headingPath().size() >= 2);
        assertThat(v2.chunks()).allMatch(c -> c.id().startsWith(c.levelId()));
    }

    @Test void unknownLevelAndDeviceFailFast() {        assertThatThrownBy(() -> catalog.level("no-such-level")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> catalog.device("p03-l01", "no-such-device")).isInstanceOf(IllegalArgumentException.class);
        assertThat(catalog.level("p03-l01").devices()).isNotEmpty();
    }
}
