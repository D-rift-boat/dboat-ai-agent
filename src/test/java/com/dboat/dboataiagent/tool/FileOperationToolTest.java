package com.dboat.dboataiagent.tool;

import com.dboat.dboataiagent.demo.app.FishMemoryApp;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FileOperationToolTest {

	@Resource
	FishMemoryApp fishMemoryApp;

	@Test
	void readFile() {
		String fileName = "垂钓手册.txt";
		FileOperationTool fileOperationTool = new FileOperationTool();
		String content = fileOperationTool.readFile(fileName);
		System.out.println(content);
	}

	@Test
	void wirteFile() {
		String fileName = "垂钓手册1.0.txt";
		String content = "2025.10.25 浙江 杭州  给点垂钓策略    写进"+fileName;
		String res = fishMemoryApp.doChatWithFileTool(content, "101");
		System.out.println(res);
	}
	@Test
	void allToolAgentTest() {
		String fileName = "垂钓手册1.0.pdf";
		String content = "注意：不要联网查询         2025.10.25 浙江 杭州  给点垂钓策略   回答注意搞好段落换行啥的，要易于阅读 写进pdf文件 文件名为"+fileName;
		String res = fishMemoryApp.doChatWithAllTool(content, "101");
		System.out.println(res);
	}
}