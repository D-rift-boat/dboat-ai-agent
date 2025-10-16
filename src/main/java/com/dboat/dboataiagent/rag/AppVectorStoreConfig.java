package com.dboat.dboataiagent.rag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.List;

/***
 * 基于内存的本地向量库配置
 * 将文档切割后的文档   经阿里 ebedding模型处理后   添加到本地向量库中
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AppVectorStoreConfig {

	//private final  simpleVectorStore;

	private final AppDocumentLoader appDocumentLoader;
	private final EmbeddingModel  dashscopeEmbeddingModel;

	@Bean
	public VectorStore appVectorStore() {
		SimpleVectorStore vectorStore = SimpleVectorStore.builder(dashscopeEmbeddingModel).build();
		List<Document> documents = appDocumentLoader.loadMarkdown();
		//把切割后的文档添加到向量存储中
		vectorStore.add(documents);
		return vectorStore;
	}




}
