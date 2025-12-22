package com.dboat.dboataiagent.demo.app;


import com.dboat.dboataiagent.advisor.MyLoggerAdvisor;
import com.dboat.dboataiagent.advisor.ReReadingAdvisor;
import com.dboat.dboataiagent.chatmermory.FileBasedChatMemory;
import com.dboat.dboataiagent.entity.FishingReport;
import com.dboat.dboataiagent.tool.FileOperationTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class FishMemoryApp {

	private final ChatClient chatClient;

	// 从类路径资源加载系统提示模板
	@Value("classpath:/prompts/system-message.txt")
	private Resource systemResource;

	@jakarta.annotation.Resource
	private ChatClient dashScopeChatClientWithLocalMemory;


	public FishMemoryApp(ChatModel dashscopeChatModel) {
		// 初始化基于内存的对话记忆
		//MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
		//		.chatMemoryRepository(new InMemoryChatMemoryRepository())
		//		.maxMessages(10)
		//		.build();

        // 初始化基于文件的对话记忆
        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);

		this.chatClient = ChatClient
				.builder(dashscopeChatModel)
				//.defaultSystem("你是野钓顾问")
				.defaultAdvisors(
						MessageChatMemoryAdvisor.builder(chatMemory).build(), //持久化会话记忆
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
				.system("你是野钓顾问")
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.call()
				.chatResponse();
		String text = chatResponse.getResult().getOutput().getText();
		log.info("{}", chatResponse.getResult().getOutput().getText());
		return text;
	}

	/**
	 * 结构化输出
	 *
	 * @param message
	 * @param chatId
	 */
	public FishingReport doChatWithFormat(String message, String chatId) {
		FishingReport report = chatClient
				.prompt()
				.user(message)
				.system("你是野钓顾问，每次回答都生成一个标题为{用户名}的垂钓report,内容为列表")
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.call()
				.entity(FishingReport.class);  // 结构化输出bean对象

		log.info("{}", report);
		return report;
	}

	/**
	 * 结构化输出
	 *
	 * @param message
	 * @param chatId
	 */
	public FishingReport doChatWithFormatByPromptTemplate(String message, String chatId) {

		// 直接使用资源创建模板
		SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemResource);
		Message systemMessage = systemPromptTemplate.createMessage(Map.of("userName", "张小敬", "systemName", "姜尚"));
		Prompt prompt = new Prompt(List.of(systemMessage));

		FishingReport report = chatClient
				.prompt(prompt)
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.call()
				.entity(FishingReport.class);  // 结构化输出bean对象

		log.info("{}", report);
		return report;
	}

	@jakarta.annotation.Resource
	private VectorStore  appVectorStore;

	/**
	 * 基于本地内存向量库 增强检索
	 *
	 * @param message
	 * @param chatId
	 */
	public FishingReport doChatWithVectorStore(String message, String chatId) {

		// 直接使用资源创建模板
		SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemResource);
		Message systemMessage = systemPromptTemplate.createMessage(Map.of("userName", "张小敬", "systemName", "姜尚"));
		Prompt prompt = new Prompt(List.of(systemMessage));

		// 创建向量库增强检索advisor
		Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
				.documentRetriever(VectorStoreDocumentRetriever.builder()
						// 相似度阈值
						.similarityThreshold(0.50)
						.vectorStore(appVectorStore)
						.build())
				.build();

		FishingReport report = chatClient
				.prompt(prompt)
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				// 开启向量库增强检索
				.advisors(retrievalAugmentationAdvisor)
				.call()
				.entity(FishingReport.class);  // 结构化输出bean对象

		log.info("{}", report);
		return report;
	}

	@jakarta.annotation.Resource
	private Advisor fishDashScopeRetrievalAdvisor;

	/**
	 * 基于本地内存向量库 增强检索
	 *
	 * @param message
	 * @param chatId
	 */
	public FishingReport doChatWithDashVectorStore(String message, String chatId) {

		// 直接使用资源创建模板
		SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(systemResource);
		Message systemMessage = systemPromptTemplate.createMessage(Map.of("userName", "张小敬", "systemName", "姜尚"));
		Prompt prompt = new Prompt(List.of(systemMessage));



		// 创建向量库增强检索advisor
		Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
				.documentRetriever(VectorStoreDocumentRetriever.builder()
						// 相似度阈值
						.similarityThreshold(0.50)
						.vectorStore(appVectorStore)
						.build())
				.build();

		FishingReport report = dashScopeChatClientWithLocalMemory
				.prompt(prompt)
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				// 开启向量库增强检索
				.advisors(fishDashScopeRetrievalAdvisor) //阿里云向量库检索增强
				.call()
				.entity(FishingReport.class);  // 结构化输出bean对象

		log.info("{}", report);
		return report;
	}

	/**
	 * 写文件能力的 会话
	 *
	 * @param message
	 * @param chatId
	 */
	public String doChatWithFileTool(String message, String chatId) {
		String text = chatClient.prompt()
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.tools(new FileOperationTool())
				.call()
				.chatResponse()
				.getResult().getOutput().getText();
		return text;
	}


	// 获取所有tool方法
	@jakarta.annotation.Resource
	private ToolCallback[] allTools;

	/**
	 * 拥有多个tool能力的 会话
	 *
	 * @param message
	 * @param chatId
	 */
	public String doChatWithAllTool(String message, String chatId) {
		String text = chatClient.prompt()
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.toolCallbacks(allTools)
				.call()
				.chatResponse()
				.getResult().getOutput().getText();
		return text;
	}

	// 获取 所有 mcp 方法
	@jakarta.annotation.Resource
	private ToolCallbackProvider toolCallbackProvider;

	//@Autowired
	//private List<McpSyncClient> mcpSyncClients;  // For sync client  拿到所有 mcp 同步方法

	/**
	 * stdio方式调用 本地mcp server
	 * @param message
	 * @param chatId
	 * @return
	 */
	public String doChatWithLocalMcp(String message, String chatId) {

		//除以下方法外  也可
		//  ToolCallback[] toolCallbacks = toolCallbackProvider.getToolCallbacks();   拿到
		ChatResponse response = chatClient.prompt()
				.toolCallbacks(toolCallbackProvider)
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.advisors(new MyLoggerAdvisor())  //日志监控
				.call()
				.chatResponse();
		String content = response.getResult().getOutput().getText();
		log.info("content: {}", content);
		return content;
	}


	/**
	 * sse 方式远程调用 mcp server
	 * @param message
	 * @param chatId
	 * @return
	 */
	public String doChatWithSSEMcp(String message, String chatId) {
		//除以下方法外  也可
		//  ToolCallback[] toolCallbacks = toolCallbackProvider.getToolCallbacks();   拿到
		ChatResponse response = chatClient.prompt()
				.toolCallbacks(toolCallbackProvider)
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.advisors(new MyLoggerAdvisor())  //日志监控
				.call()
				.chatResponse();
		String content = response.getResult().getOutput().getText();
		log.info("content: {}", content);
		return content;
	}


	//SSE 传输（半双工）  流式响应
	public Flux<String> dochatWithSSE(String message, String chatId) {
		// 直接 返回chatResponse 中的  content内容即可（即 String text = chatResponse.getResult().getOutput().getText()）
		Flux<String> flux = chatClient
				.prompt()
				.system("你是野钓顾问")
				.user(message)
				.advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, chatId))
				.stream()
				.content();
		// subscribe 监听flux 响应式内容    可以相当于异步执行额外的方法   这里监听到flux内容 就打一下日志
		flux.subscribe(content -> log.info("content: {}", content));
		return flux;
	}
}
