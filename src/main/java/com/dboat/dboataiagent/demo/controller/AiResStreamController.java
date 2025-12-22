package com.dboat.dboataiagent.demo.controller;


import com.dboat.dboataiagent.demo.app.FishMemoryApp;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;

@RequestMapping("/ai")
@RestController
public class AiResStreamController {

	@Resource
	private FishMemoryApp fishMemoryApp;

	@GetMapping("/syncChat")
	public String syncChat(String message, String chatId) {
		String res = fishMemoryApp.dochat(message, chatId);
		return res;
	}

	/**
	 * flux 形式 流式相响应
	 * @param message
	 * @param chatId
	 * @return
	 */
	@GetMapping(value = "/fluxChat",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Flux<String> fluxChat(String message, String chatId) {
		return fishMemoryApp.dochatWithSSE(message, chatId);
	}

	/**
	 * SSE ServerSentEvent 形式 发流式响应
	 * @param message
	 * @param chatId
	 * @return
	 */
	@GetMapping(value = "/serverSentEventChat")
	public Flux<ServerSentEvent<String>> serverSentEventChat(String message, String chatId) {
		return fishMemoryApp.dochatWithSSE(message, chatId)
				.map(chunk -> ServerSentEvent.<String>builder()
						.data(chunk)
						.build());
	}


	/**
	 * SSE ServerSentEvent 形式 发流式响应
	 * @param message
	 * @param chatId
	 * @return
	 */
	@GetMapping(value = "/sseEmitterChat")
	public SseEmitter sseEmitterChat(String message, String chatId) {
		// 创建一个 超时时间 为 3 分钟 即180秒 的sse 连接（允许连接保持180秒（3分钟）的活动时间，防止连接无限期占用服务器资源）
		SseEmitter sseEmitter = new SseEmitter(180000L);

		// 获取 Flux 响应式数据流 通过订阅推送给 sseEmitter
		// 失败 completeWithError 告诉 SSE 监听器连接失败 并关闭 sse连接
		// 成功 complete 告诉 SSE 监听器连接成功 并关闭sse连接
		fishMemoryApp.dochatWithSSE(message, chatId)
				.subscribe(chunk -> {
					try {
						sseEmitter.send(chunk);
					} catch (IOException e) {
						sseEmitter.completeWithError(e);
					}
				}, sseEmitter::completeWithError, sseEmitter::complete);
		// 把 sse 连接信息发给对方  对方会订阅该发送器 接收其信息
		return sseEmitter;
	}

}
