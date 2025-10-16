package com.dboat.dboataiagent.rag;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetriever;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrieverOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/***
 * 云向量库 配置
 */
@Configuration
@Slf4j
public class AppCloudVectorStoreConfig {

	private static final String indexName = "fishing";

	@Value("${spring.ai.dashscope.api-key}")
	private String dashScopeApiKey;

	@Bean
	public Advisor fishDashScopeRetrievalAdvisor() {
		DashScopeApi dashScopeApi = DashScopeApi.builder()
				.apiKey(dashScopeApiKey)
				.build();
		// 阿里云向量库 检索器
		DocumentRetriever retriever = new DashScopeDocumentRetriever(dashScopeApi,
				DashScopeDocumentRetrieverOptions.builder()
						.withIndexName(indexName)
						.withRerankTopN(5)
						.build());

		// 基于阿里云向量库的向量库增强检索advisor
		Advisor fishDashScopeRetrievalAdvisor = RetrievalAugmentationAdvisor.builder()
				.documentRetriever(retriever)
				.build();

		return fishDashScopeRetrievalAdvisor;

	}

}
