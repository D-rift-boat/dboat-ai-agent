package com.dboat.dboataiagent.rag;

import com.dboat.dboataiagent.DboatAiAgentApplication;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Lazy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = DboatAiAgentApplication.class)
class AppDocumentLoaderTest {

	@Resource
	AppDocumentLoader appDocumentLoader;

	@Autowired
	@Lazy
	VectorStore postgresqlVectorStore;

	/***
	 * 文档切割测试
	 */
	@Test
	void loadMarkdown() {
		List<Document> documents = appDocumentLoader.loadMarkdown();
		System.out.println(documents);
	}

	/***
	 * 文档切割转换测试（细化切割）
	 */
	@Test
	void loadMarkdownAndTransform() {
		List<Document> documents = appDocumentLoader.loadMarkdown();
		List<Document> docList = appDocumentLoader.splitDocumentListByMyToken(documents);
		System.out.println(docList);
	}

	/***
	 * 文档切割转换测试（细化切割   大模型辅助提取元信息）
	 */
	@Test
	void loadMarkdownAndGetMetaInfo() {
		List<Document> documents = appDocumentLoader.loadMarkdown();
		ArrayList<Document> list = new ArrayList<>();
		list.addAll(documents);
		List<Document> docList = appDocumentLoader.getMetaInfoByKeyword(list);
		System.out.println(docList);
	}

	@Test
	void testPostgresqlVectorStore() {
		List<Document> documents = List.of(
				new Document("Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!! Spring AI rocks!!", Map.of("meta1", "meta1")),
				new Document("The World is Big and Salvation Lurks Around the Corner"),
				new Document("You walk forward facing the past and you turn back toward the future.", Map.of("meta2", "meta2")));

// Add the documents to PGVector
		postgresqlVectorStore.add(documents);

// Retrieve documents similar to a query
		List<Document> results = this.postgresqlVectorStore.similaritySearch(SearchRequest.builder().query("Spring").topK(5).build());
	}
}