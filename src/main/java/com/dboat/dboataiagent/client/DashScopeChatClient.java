package com.dboat.dboataiagent.client;

import com.dboat.dboataiagent.chatmermory.FileBasedChatMemory;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class DashScopeChatClient {

	private final ChatModel dashScopeChatModel;

	@Bean
	public ChatClient dashScopeChatClientWithLocalMemory() {
		// 初始化基于文件的对话记忆
		String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
		ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
		ChatClient chatClient = ChatClient.builder(dashScopeChatModel)
				.defaultAdvisors(
						MessageChatMemoryAdvisor.builder(chatMemory).build(), //持久化会话记忆 本地文件形式存储
						new SimpleLoggerAdvisor()
				)
				.build();


		return chatClient;
	}
}
