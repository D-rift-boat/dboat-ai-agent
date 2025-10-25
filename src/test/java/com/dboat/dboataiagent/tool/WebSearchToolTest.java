package com.dboat.dboataiagent.tool;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest
class WebSearchToolTest {

	@Value("${search-api.api-key}")
	private String searchApiKey;

	@Test
	void searchWeb() {
		WebSearchTool webSearchTool = new WebSearchTool(searchApiKey);
		String res = webSearchTool.searchWeb("今天杭州天气如何？");
		System.out.println(res);

	}
}