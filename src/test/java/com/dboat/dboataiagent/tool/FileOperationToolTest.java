package com.dboat.dboataiagent.tool;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FileOperationToolTest {

	@Test
	void readFile() {
		String fileName = "垂钓手册.txt";
		FileOperationTool fileOperationTool = new FileOperationTool();
		String content = fileOperationTool.readFile(fileName);
		System.out.println(content);
	}

	@Test
	void wirteFile() {
		String fileName = "垂钓手册.txt";
		String content = "垂钓手册第一条：天下钓手 唯鱼是举";
		FileOperationTool fileOperationTool = new FileOperationTool();
		String result = fileOperationTool.wirteFile(fileName, content);
		System.out.println(result);
	}
}