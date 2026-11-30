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

    /** 教材里真实存在的配置命令应召回该关卡内的证据块。 */
    @Test void realCommandRetrievesScopedVerifiedEvidence() {
        var ev = retriever.retrieve("p03-l01", "R1", initial(), "ip address 10.1.12.1 255.255.255.0");
        assertThat(ev).isNotEmpty();
        assertThat(ev.size()).isLessThanOrEqualTo(4);
        for (var e : ev) {
            assertThat(e.id()).startsWith("p03-l01");
            assertThat(e.content()).isNotBlank();
            assertThat(e.type()).isNotBlank();
            assertThat(e.reviewStatus()).isNotBlank();
        }
        // p03-l01 的该命令块为 verified 配置，应排在前列
        assertThat(ev.getFirst().reviewStatus()).isEqualTo("verified");
    }

    @Test void respectsTopKAndCharBudget() {
        var ev = retriever.retrieve("p03-l01", "R1", initial(), "ip route-static 0.0.0.0 0.0.0.0 10.1.12.2");
        assertThat(ev.size()).isLessThanOrEqualTo(4);
        int total = ev.stream().mapToInt(e -> e.content().length()).sum();
        assertThat(total).isLessThanOrEqualTo(1500 + 200); // 预算含截断标注的少量溢出
    }

    /** 语料中不存在的乱码命令不应产生噪声注入。 */
    @Test void irrelevantQueryProducesNoEvidence() {
        assertThat(retriever.retrieve("p03-l01", "R1", initial(), "qqzzxy wxyz banana42")).isEmpty();
    }

    /** 检索作用域限定在绑定关卡内，不会跨关卡召回。 */
    @Test void neverLeaksAcrossLevels() {
        List<String> levels = List.of("p01-l01", "p03-l01", "p06-l02");
        for (String lv : levels) {
            var ev = retriever.retrieve(lv, retriever.defaultFocusDevice(lv), initial(), "system-view");
            assertThat(ev.stream().map(SimulationRetriever.Evidence::id).filter(id -> !id.startsWith(lv)).toList())
                .as("evidence from level " + lv + " must stay in scope").isEmpty();
        }
    }

    /** 向量路整体关闭时只丢该路：BM25 仍能召回，不阻断命令；top-k 随配置生效。 */
    @Test void vectorDisabledFallsBackToLexicalRecall() {
        var noVector = new SimulationRetriever(catalog, false, 4, 1500);
        var ev = noVector.retrieve("p03-l01", "R1", initial(), "ip address 10.1.12.1 255.255.255.0");
        assertThat(ev).isNotEmpty();
        assertThat(ev.getFirst().id()).startsWith("p03-l01");
        var narrow = new SimulationRetriever(catalog, true, 1, 300);
        assertThat(narrow.retrieve("p03-l01", "R1", initial(), "ip route-static 0.0.0.0 0.0.0.0 10.1.12.2")).hasSize(1);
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
