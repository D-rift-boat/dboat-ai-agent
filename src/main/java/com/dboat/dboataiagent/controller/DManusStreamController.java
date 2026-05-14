package com.dboat.dboataiagent.controller;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.dboat.dboataiagent.agent.DManus;
import com.dboat.dboataiagent.agent.model.AgentState;
import com.dboat.dboataiagent.session.DManusSessionManager;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * DManus流式智能体控制器
 * 提供基于BaseAgent.runAsyncStream方法的流式传输接口
 */
@RestController
@RequestMapping("/manus")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "DManus流式智能体接口", description = "提供基于BaseAgent.runAsyncStream方法的流式传输服务")
public class DManusStreamController {

    private final DManusSessionManager sessionManager;

    @Resource
    private DashScopeChatModel dashScopeChatModel;

    @Resource
    private ToolCallback[] allTools;

    /**
     * 创建新的会话
     * @return 会话ID
     */
    @PostMapping("/session/create")
    @Operation(summary = "创建新会话", description = "创建一个新的DManus智能体会话，返回会话ID")
    public ResponseEntity<Map<String, String>> createSession() {
        // 创建新的DManus实例
        String sessionId = sessionManager.createSession(new DManus(allTools, dashScopeChatModel));
        Map<String, String> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("message", "会话创建成功");
        return ResponseEntity.ok(response);
    }

    /**
     * 终止指定会话
     * @param sessionId 会话ID
     * @return 操作结果
     */
    @DeleteMapping("/session/{sessionId}")
    @Operation(summary = "终止会话", description = "根据会话ID终止指定的DManus智能体会话")
    public ResponseEntity<Map<String, Object>> terminateSession(
            @Parameter(description = "会话ID") @PathVariable String sessionId) {
        boolean success = sessionManager.terminateSession(sessionId);
        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("success", success);
        response.put("message", success ? "会话终止成功" : "会话不存在或终止失败");
        return ResponseEntity.ok(response);
    }

    /**
     * 获取会话状态
     * @param sessionId 会话ID
     * @return 会话状态
     */
    @GetMapping("/session/{sessionId}/status")
    @Operation(summary = "获取会话状态", description = "获取指定会话的当前状态")
    public ResponseEntity<Map<String, Object>> getSessionStatus(
            @Parameter(description = "会话ID") @PathVariable String sessionId) {
        AgentState state = sessionManager.getSessionState(sessionId);
        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", sessionId);
        response.put("exists", sessionManager.hasSession(sessionId));
        response.put("state", state != null ? state.name() : "SESSION_NOT_FOUND");
        return ResponseEntity.ok(response);
    }

    /**
     * 获取所有活跃会话
     * @return 活跃会话ID列表
     */
    @GetMapping("/sessions")
    @Operation(summary = "获取所有活跃会话", description = "获取当前所有活跃的会话ID列表")
    public ResponseEntity<Map<String, Object>> getAllActiveSessions() {
        Set<String> sessionIds = sessionManager.getAllActiveSessionIds();
        Map<String, Object> response = new HashMap<>();
        response.put("count", sessionIds.size());
        response.put("sessions", sessionIds);
        return ResponseEntity.ok(response);
    }

    /**
     * 流式执行智能体任务
     * @param sessionId 会话ID
     * @param prompt 用户提示
     * @return SSE流
     */
    @PostMapping("/session/{sessionId}/doChatWithManus")
    @Operation(summary = "流式执行任务", description = "使用DManus.runAsyncStream方法流式执行任务")
    public SseEmitter doChatWithManus(
            @Parameter(description = "会话ID") @PathVariable String sessionId,
            @Parameter(description = "用户提示") @RequestParam String prompt) {
        
        DManus dManus = sessionManager.getSession(sessionId);
        
        if (dManus == null) {
            // 创建一个错误SSE并立即完成
            SseEmitter errorEmitter = new SseEmitter();
            try {
                errorEmitter.send(SseEmitter.event()
                        .name("error")
                        .data("会话不存在"));
                errorEmitter.complete();
            } catch (IOException e) {
                errorEmitter.completeWithError(e);
            }
            return errorEmitter;
        }
        
        if (dManus.getAgentState() == AgentState.RUNNING) {
            // 创建一个错误SSE并立即完成
            SseEmitter errorEmitter = new SseEmitter();
            try {
                errorEmitter.send(SseEmitter.event()
                        .name("error")
                        .data("会话正在执行中，请等待完成后再试"));
                errorEmitter.complete();
            } catch (IOException e) {
                errorEmitter.completeWithError(e);
            }
            return errorEmitter;
        }
        
        // 使用DManus的runAsyncStream方法
        return dManus.runAsyncStream(prompt);
    }

}