package com.hmlab.ensp.simulation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hmlab.ensp.workbench.KnowledgeCatalog;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.util.List;
import static com.hmlab.ensp.simulation.SimulationTypes.initial;
import static org.assertj.core.api.Assertions.*;

class SimulationRetrieverTest {
    private static SimulationRetriever retriever;
    private static KnowledgeCatalog catalog;

    @BeforeAll static void build() {
        catalog = new KnowledgeCatalog(new ObjectMapper());
        retriever = new SimulationRetriever(catalog);
    }

    @Test void blankLevelOrCommandReturnsNothing() {
        assertThat(retriever.retrieve(null, "R1", initial(), "system-view")).isEmpty();
        assertThat(retriever.retrieve("", "R1", initial(), "system-view")).isEmpty();
        assertThat(retriever.retrieve("p03-l01", "R1", initial(), "  ")).isEmpty();
    }

    @Test void defaultFocusDeviceIsFirstLevelDevice() {
        assertThat(retriever.defaultFocusDevice("p03-l01")).isEqualTo("R1");
        assertThat(retriever.defaultFocusDevice("no-such-level")).isEmpty();
    }

    /** 教材里真实存在的配置命令应召回证据块，且不再按当前关卡裁剪。 */
    @Test void realCommandRetrievesEvidenceWithoutLevelScope() {
        var ev = retriever.retrieve("p03-l01", "R1", initial(), "ip address 10.1.12.1 255.255.255.0");
        assertThat(ev).isNotEmpty();
        assertThat(ev.size()).isLessThanOrEqualTo(4);
        for (var e : ev) {
            assertThat(e.content()).isNotBlank();
            assertThat(e.type()).isNotBlank();
            assertThat(e.reviewStatus()).isNotBlank();
        }
        assertThat(ev).anyMatch(e -> e.id().startsWith("p03-l01"));
    }

    @Test void respectsTopKAndCharBudget() {
        var ev = retriever.retrieve("p03-l01", "R1", initial(), "ip route-static 0.0.0.0 0.0.0.0 10.1.12.2");
        assertThat(ev.size()).isLessThanOrEqualTo(4);
        int total = ev.stream().mapToInt(e -> e.content().length()).sum();
        assertThat(total).isLessThanOrEqualTo(1500 + 200); // 预算含截断标注的少量溢出
    }

    /** 语料中不存在的乱码命令不应产生 BM25 噪声注入（向量路关闭时验证）。 */
    @Test void irrelevantQueryProducesNoEvidence() {
        var lexical = new SimulationRetriever(catalog, false, 3, 700);
        assertThat(lexical.retrieve("p03-l01", "R1", initial(), "qqzzxy wxyz banana42")).isEmpty();
    }

    /** 检索不再按关卡预过滤：用无关关卡 id 也能召回其他关卡的证据。 */
    @Test void fullTextSearchIgnoresLevelScope() {
        var ev = retriever.retrieve("p01-l01", "R1", initial(), "ip address 10.1.12.1 255.255.255.0");
        assertThat(ev).isNotEmpty();
        assertThat(ev).anyMatch(e -> !e.id().startsWith("p01-l01"));
    }

    /** 向量路整体关闭时只丢该路：BM25 仍能召回，不阻断命令；top-k 随配置生效。 */
    @Test void vectorDisabledFallsBackToLexicalRecall() {
        var noVector = new SimulationRetriever(catalog, false, 4, 1500);
        var ev = noVector.retrieve("p03-l01", "R1", initial(), "ip address 10.1.12.1 255.255.255.0");
        assertThat(ev).isNotEmpty();
        assertThat(ev).anyMatch(e -> e.id().startsWith("p03-l"));
        var narrow = new SimulationRetriever(catalog, true, 1, 300);
        assertThat(narrow.retrieve("p03-l01", "R1", initial(), "ip route-static 0.0.0.0 0.0.0.0 10.1.12.2")).hasSize(1);
    }

    /** hcna 发布物只含教材回显语料，且不按关卡过滤：无关卡 id 也能全文召回。 */
    @Test void echoReleaseSearchesWithoutLevelScope() {
        var echo = new KnowledgeCatalog(new ObjectMapper(), "hcna");
        var retrieverEcho = new SimulationRetriever(echo);
        var ev = retrieverEcho.retrieve("p99-l99", "R1", initial(), "display version");
        assertThat(ev).isNotEmpty();
        assertThat(ev).allMatch(e -> e.id().startsWith("hcna-l"));
    }

    /** v2 语义切分 + 命令缩写归一化：不依赖 embedding 也能用 BM25 召回真实命令块。 */
    @Test void semanticV2ReleaseRecallsCommandsWithAliasNormalization() {
        var v2 = new KnowledgeCatalog(new ObjectMapper(), "v2");
        var retrieverV2 = new SimulationRetriever(v2);
        var exact = retrieverV2.retrieve("p03-l01", "R1", initial(), "ip address 10.1.12.1 255.255.255.0");
        assertThat(exact).isNotEmpty();
        assertThat(exact.getFirst().content()).contains("ip address 10.1.12.1");
        var alias = retrieverV2.retrieve("p03-l03", "R1", initial(), "disp ip routing-table");
        assertThat(alias).isNotEmpty();
        assertThat(alias.getFirst().content()).contains("display ip routing-table");
        assertThat(alias).allMatch(e -> !"conflict".equals(e.reviewStatus()));
    }
}
