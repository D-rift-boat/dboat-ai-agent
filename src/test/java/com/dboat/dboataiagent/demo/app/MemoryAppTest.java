package com.dboat.dboataiagent.demo.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
class MemoryAppTest {

	@Resource
	private MemoryApp memoryApp;

	@Test
	void dochat() {
		String uuid = UUID.randomUUID().toString();

		//第一轮
		String chat = memoryApp.dochat("你是谁？", uuid);
		System.out.println(chat);

		//第一轮
		chat = memoryApp.dochat("我是钓手A", uuid);
		System.out.println(chat);

	//	第二轮
		chat = memoryApp.dochat("我是谁？", uuid);
		System.out.println(chat);


	}
}