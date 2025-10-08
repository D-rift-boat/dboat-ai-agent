package com.dboat.dboataiagent.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController("/demo")
@Tag(name = "demo")
class MyController {

    private final ChatClient chatClient;

    public MyController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.defaultSystem("你是野钓顾问").build();
    }

    @GetMapping("/ai")
    @Operation(summary = "ai")
    String generation(String userInput) {
        return this.chatClient.prompt()
            .user(userInput)
            .call()
            .content();
    }

    @GetMapping("/aiChatResponse")
    @Operation(summary = "aiChatResponse")
    ChatResponse generationRes(String userInput) {
        return this.chatClient.prompt()
            .user(userInput)
            .call()
            .chatResponse();
    }
}