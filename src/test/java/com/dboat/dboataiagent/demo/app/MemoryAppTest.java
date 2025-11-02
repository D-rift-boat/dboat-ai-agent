package com.dboat.dboataiagent.demo.app;

import com.dboat.dboataiagent.entity.FishingReport;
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

	@Test
	void doChatFormat(){
		FishingReport fishingReport = memoryApp.doChatWithFormat("今晚6.30-8点黄金窗口期，因为水位大幅下降 导致窝子里没有鱼了？", "1");
		System.out.println(fishingReport);
	}

	@Test
	void doChatWithFormatByPromptTemplate() {
		FishingReport fishingReport = memoryApp.doChatWithFormatByPromptTemplate("我现在用蚯蚓和玉米钓 怎么样？", "2");
	}

	@Test
	void doChatWithVectorStore() {
		FishingReport fishingReport = memoryApp.doChatWithVectorStore("水位更加下降了 我目标是钓鲤鱼、草鱼怎么搞", "2");
	}

	@Test
	void doChatWithDashVectorStore() {
		FishingReport fishingReport = memoryApp.doChatWithDashVectorStore("现在是2025.10.16 我在浙江千岛湖  我目标是钓鲤鱼、草鱼怎么搞", "3");
	}

	@Test
	void doChatWithFormat() {
	}

	@Test
	void doChatWithLocalMcp() {
		String chat = memoryApp.doChatWithLocalMcp("今天是2025.10.30，明天我要在浙江千岛湖 给我推荐一个钓鱼地点","102");
		System.out.println(chat);
	}


	@Test
	void doChatWithLocalMcServer() {
		String chat = memoryApp.doChatWithSSEMcp("去服务器找下  1.png 这个图片","103");
		System.out.println(chat);
	}
}