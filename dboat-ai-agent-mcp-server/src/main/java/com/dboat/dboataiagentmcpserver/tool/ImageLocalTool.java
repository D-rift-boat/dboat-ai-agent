package com.dboat.dboataiagentmcpserver.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class ImageLocalTool {

	private final static String imagePath = "D:\\photo";

	@Tool(description = "search image from server")
	public String getLocalImage(@ToolParam(description = "image name") String name) {
		return imagePath + "\\" + name;
	}


}
