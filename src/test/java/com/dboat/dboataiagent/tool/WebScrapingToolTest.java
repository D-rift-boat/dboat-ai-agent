package com.dboat.dboataiagent.tool;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebScrapingToolTest {

	@Test
	void scrapeWeb() {
		WebScrapingTool webScrapingTool = new WebScrapingTool();
		String html = webScrapingTool.scrapeWeb("https://www.baidu.com");
		System.out.println(html);
	}

}