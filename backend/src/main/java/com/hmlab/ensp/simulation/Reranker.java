package com.hmlab.ensp.simulation;

import java.util.List;

/** 在线精排模型抽象；未配置或调用失败时由检索器自动退回 RRF 排序。 */
public interface Reranker {

    boolean configured();

    /**
     * @param query     原始查询
     * @param documents 候选文档正文，按 RRF 顺序传入
     * @param topN      期望返回条数
     * @return 文档下标与相关度分数；失败返回空列表
     */
    List<Hit> rerank(String query, List<String> documents, int topN);

    record Hit(int index, double score) {
    }
}
