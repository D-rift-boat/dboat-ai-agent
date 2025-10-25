package com.dboat.dboataiagent.tool;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class WebSearchTool {
	// SearchAPI 的搜索接口地址
	private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";

	private final String searchApiKey;

	public WebSearchTool(String searchApiKey) {
		this.searchApiKey = searchApiKey;
	}

	@Tool(description = "Search for information from Baidu Search Engine")
	public String searchWeb(
			@ToolParam(description = "Search query keyword") String query) {
		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("q", query);
		paramMap.put("api_key", searchApiKey);
		paramMap.put("engine", "baidu");
		try {
			// 2. 使用Hutool HttpUtil发送GET请求，获取响应字符串
			log.info("调用网页搜索接口，关键词：{}", query);
			String response = HttpUtil.get(SEARCH_API_URL, paramMap);
			log.debug("搜索接口返回原始数据：{}", response);
			// 取出返回结果的前 5 条
			JSONObject jsonObject = JSONUtil.parseObj(response);
			// 提取 organic_results 部分
			JSONArray organicResults = jsonObject.getJSONArray("organic_results");
			List<Object> objects = organicResults.subList(0, 5);
			// 拼接搜索结果为字符串
			String result = objects.stream().map(obj -> {
				JSONObject tmpJSONObject = (JSONObject) obj;
				return tmpJSONObject.toString();
			}).collect(Collectors.joining(","));
			return result;
		} catch (Exception e) {
			return "Error searching Baidu: " + e.getMessage();
		}
	}
}
