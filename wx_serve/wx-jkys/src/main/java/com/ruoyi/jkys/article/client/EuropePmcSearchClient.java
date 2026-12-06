package com.ruoyi.jkys.article.client;

/**
 * 可替换的 Europe PMC 检索接口，便于单元测试和后续替换实现。
 */
public interface EuropePmcSearchClient
{
    EuropePmcClient.SearchPage search(String query, int page, int size) throws Exception;
}
