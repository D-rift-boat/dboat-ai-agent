package com.dboat.dboataiagent.agent;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.dboat.dboataiagent.advisor.MyLoggerAdvisor;
import com.dboat.dboataiagent.chatmermory.FileBasedChatMemory;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

/**
 * 拥有自主规划能力的超级智能体
 */
@EqualsAndHashCode(callSuper = true)
@Component
public class DManus extends ToolAgent{

	public DManus(ToolCallback[] allTools, DashScopeChatModel dashScopeChatModel) {
		super(allTools);
		this.setName("Dboat_Manus");
		String SYSTEM_PROMPT = "You are Dboat_Manus, an all-capable AI assistant, aimed at solving any task presented by the user. " +
				"You have various tools at your disposal that you can call upon to efficiently complete complex requests. ";
		String NEXT_STEP_PROMPT = " Based on user needs, proactively select the most appropriate tool or combination of tools. " +
				"For complex tasks, you can break down the problem and use different tools step by step to solve it. " +
				"After using each tool, clearly explain the execution results and suggest the next steps." +
				" If you want to stop the interaction at any point, use the `terminate` tool/function call. ";
		this.setSystemPrompt(SYSTEM_PROMPT);
		this.setNextStepPrompt(NEXT_STEP_PROMPT);
		this.setMaxSteps(10);

		// 初始化基于文件的对话记忆
		String fileDir = System.getProperty("user.dir") + "/tmp/runAsyncStream-memory";
		ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
		//初始化 ai client
		ChatClient chatClient = ChatClient.builder(dashScopeChatModel)
				.defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build(),
						new MyLoggerAdvisor())
				.build();
		this.setChatClient(chatClient);
	}
}
