package com.dboat.dboataiagentmcpserver;

import com.dboat.dboataiagentmcpserver.tool.ImageLocalTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DboatAiAgentMcpServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(DboatAiAgentMcpServerApplication.class, args);
	}

	@Bean
	public ToolCallbackProvider weatherTools(ImageLocalTool imageLocalTool) {
		return MethodToolCallbackProvider.builder().toolObjects(imageLocalTool).build();
	}

}
