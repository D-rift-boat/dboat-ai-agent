package com.dboat.dboataiagent.demo.app;


import com.dboat.dboataiagent.demo.advisor.ReReadingAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MemoryApp {

	private final ChatClient chatClient;

	public MemoryApp(ChatModel dashscopeChatModel) {


		// 初始化基于内存的对话记忆
		MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
				.chatMemoryRepository(new InMemoryChatMemoryRepository())
				.maxMessages(10)
				.build();

		this.chatClient = ChatClient
				.builder(dashscopeChatModel)
				.defaultSystem("你是野钓顾问")
				.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build(),
						new ReReadingAdvisor(),     // 自定义重读问题拦截器  减少幻读  精准理解问题  但是token开销大 通常不使用
						new SimpleLoggerAdvisor() // 打印日志  需要手动置为debug级别
				)
				.build();
	}


	/**
	 * 基础聊天
	 *
	 * @param message
	 * @param chatId
	 */
	public String dochat(String message, String chatId) {
		ChatResponse chatResponse = chatClient
				.prompt()
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.call()
				.chatResponse();
		String text = chatResponse.getResult().getOutput().getText();
		log.info("{}", chatResponse.getResult().getOutput().getText());
		return text;
	}
}
