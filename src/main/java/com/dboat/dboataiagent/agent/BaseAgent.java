package com.dboat.dboataiagent.agent;

import cn.hutool.core.util.StrUtil;
import com.dboat.dboataiagent.agent.model.AgentState;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.util.ArrayList;
import java.util.List;

@Data
public abstract class BaseAgent {

	private static final Logger log = LoggerFactory.getLogger(BaseAgent.class);
	// 名称
	private String name;
	private String description;

	//提示词
	private String systemPrompt;
	private String nextStepPrompt;

	// 状态
	private AgentState agentState = AgentState.IDLE;

	//执行步骤
	private int currentStep = 0;
	private int maxSteps = 10;

	//大模型
	private ChatClient chatClient;

	//会话记录
	private List<Message> memoryList = new ArrayList<>();

	/**
	 * 运行代理
	 * @return
	 */
	public String run(String userPrompt) {
		//非 空闲状态 则抛出异常  只有空闲状态才可用
		if (agentState != AgentState.IDLE){
			throw new RuntimeException("Can not run agent,Agent state：" + this.agentState);
		}
		if (StrUtil.isBlank(userPrompt)){
			throw new RuntimeException("Can not run agent with empty prompt");
		}

		//执行状态切换
		agentState = AgentState.RUNNING;
		memoryList.add(new UserMessage(userPrompt));
		List<String> resultList = new ArrayList<>();

		try {
			//循环执行步骤 step
			for (int i = 1; i < maxSteps+1 && agentState != AgentState.FINISHED; i++) {
				//当前步骤序号
				currentStep = i;

				//执行步骤（调用执行链各步骤）、记录会话历史
				String stepResult = step();
				stepResult = "Step " + currentStep + ": " + stepResult;
				resultList.add(stepResult);
				log.info("Executing step: {}/{},{}", currentStep,maxSteps,stepResult);
			}

			if (currentStep >= maxSteps){
				agentState = AgentState.FINISHED;
				log.info("Terminated：Reached max step：{}",maxSteps);
			}

			//返回结果列表  每个结果间换行
			return String.join("\n", resultList);
		} catch (Exception e) {
			log.error("Error running agent:",e);
			agentState = AgentState.ERROR;
			return "Error running agent:" + e.getMessage();
		} finally {
			//清理资源
			this.cleanup();
		}
	}

	/**
	 * 定义单个步骤（抽象方法）
	 * @return
	 */
	public abstract String step();

	/**
	 * 清理资源
	 */
	public void cleanup() {

	}


}
