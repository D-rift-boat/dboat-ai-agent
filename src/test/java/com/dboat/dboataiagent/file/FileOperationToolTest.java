package com.dboat.dboataiagent.file;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FileOperationToolTest {

	@Test
	void readFile() {
		String fileName = "垂钓手册.txt";
		String content = FileOperationTool.readFile(fileName);
		System.out.println(content);
	}

	@Test
	void wirteFile() {
		String fileName = "垂钓手册.txt";
		String content = "垂钓手册第一条：天下钓手 唯鱼是举";
		String result = FileOperationTool.wirteFile(fileName, content);
		System.out.println(result);
	}
}