package com.dboat.dboataiagent.agent;


import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.dboat.dboataiagent.agent.model.AgentState;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 处理工具调用的基础代理类，具体实现了think和act方法，可以用作创建实例的父类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Slf4j
public class ToolAgent extends ReactAgent {

	/**
	 * 可用工具
	 */
	private final ToolCallback[] toolCallbacks;

	/**
	 * ai工具调用结果
	 */
	private ChatResponse toolCallChatResponse;

	/**
	 * 工具调用管理器
	 */
	private ToolCallingManager toolCallingManager;
	/**
	 * 禁用SpringAI内置的工具调用机制，自己维护选项和消息上下文
	 */
	private final ChatOptions chatOptions;

	public ToolAgent(ToolCallback[] toolCallbacks) {
		//调用父类构造方法
		super();
		this.toolCallbacks = toolCallbacks;
		this.toolCallingManager = ToolCallingManager.builder().build();
		//禁用SpringAI内置的工具调用机制，自己维护选项和消息上下文
		this.chatOptions = DashScopeChatOptions.builder()
				//禁用SpringAI内置的工具调用机制， 将工具调用权交给 自己控制（act() 才能执行工具调用）
				.withInternalToolExecutionEnabled(false)
				.build();
	}

	/**
	 * Process current state and decide next actions using tools
	 * @return
	 */
	@Override
	public boolean think() {
		try {
			if (StrUtil.isNotBlank(this.getNextStepPrompt())){
				//封装下一步调用信息进历史记录
				this.getMemoryList().add(new UserMessage(this.getNextStepPrompt()));
			}
			//将整个会话记录、可用工具交给ai  ai思考下一步干嘛
			List<Message> memoryList = this.getMemoryList();
			Prompt prompt = new Prompt(memoryList, this.chatOptions);
			ChatResponse chatResponse = this.getChatClient().prompt(prompt)
					.system(getSystemPrompt())
					//这里挂载工具也只是让 ai 思考需要用什么工具、怎么用，ai没有直接的工具调用权
					.toolCallbacks(toolCallbacks)
					.call()
					.chatResponse();
			//记录结果 用于act()
			this.toolCallChatResponse = chatResponse;
			AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
			//获取下一步要调用的工具列表
			List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
			log.info("思考结果："+assistantMessage.getText());

			String thinkRes = toolCalls.stream().map(toolCall ->
				String.format("工具名称：%s ,参数： %s", toolCall.name(), toolCall.arguments())
			).collect(Collectors.joining("\n"));
			if (StrUtil.isBlank(thinkRes)){
				log.info("思考后 无需继续调用工具");
				//手动记录调用结果
				getMemoryList().add(assistantMessage);
				return false;
			}else {
				log.info("思考结果将于调用工具："+thinkRes);
				//不用记录结果  接下来的 act() 会记录回话
				return true;
			}
		} catch (Exception e) {
			log.error("agent {} 思考时异常: {}",getName(),e.getMessage(),e);
			return false;
		}
	}

	/**
	 * 执行工具调用 并处理结果
	 * @return
	 */
	@Override
	public String act() {
		//看是否要调用工具
		if (!this.toolCallChatResponse.hasToolCalls()){
			return "无需进行工具调用";
		}
		Prompt prompt = new Prompt(getMemoryList(), this.chatOptions);
		//工具调用
		ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallChatResponse);
		//记录工具调用结果 到 会话历史
		setMemoryList(toolExecutionResult.conversationHistory());
		ToolResponseMessage last = (ToolResponseMessage)toolExecutionResult.conversationHistory().getLast();
		//这里用stream遍历 ai调用工具后的结果  是因为 ai可能在工具调用完成后  觉得还要更多的 工具调用 进行下一步的操作
		String toolRes = last.getResponses().stream().map(toolResponse -> String.format("工具名称：%s ,参数： %s", toolResponse.name(), toolResponse.responseData()))
				.collect(Collectors.joining("\n"));
		log.info("act 结果: {}",toolRes);
		//判断是否调用了终止步骤工具
		boolean isTerminate = last.getResponses().stream().anyMatch(toolResponse -> toolResponse.name().equals("doTerminate"));
		if (isTerminate){
			log.info("agent 所有步骤结束");
			setAgentState(AgentState.FINISHED);
		}
		return toolRes;
	}
}
