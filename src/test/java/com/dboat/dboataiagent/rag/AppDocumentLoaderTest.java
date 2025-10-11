package com.dboat.dboataiagent.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppDocumentLoaderTest {

	@Resource
	AppDocumentLoader appDocumentLoader;

	/***
	 * 文档切割测试
	 */
	@Test
	void loadMarkdown() {
		List<Document> documents = appDocumentLoader.loadMarkdown();
		System.out.println(documents);
	}
}