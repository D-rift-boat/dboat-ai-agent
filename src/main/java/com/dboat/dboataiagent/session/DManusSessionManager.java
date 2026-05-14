package com.dboat.dboataiagent.session;

import com.dboat.dboataiagent.agent.DManus;
import com.dboat.dboataiagent.agent.model.AgentState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * DManus会话管理器
 * 负责管理多个DManus实例，支持会话隔离和并发处理
 */
@Component
@Slf4j
public class DManusSessionManager {

    /**
     * 存储会话ID与DManus实例的映射关系
     * 使用ConcurrentHashMap保证线程安全
     */
    private final Map<String, DManus> sessionMap = new ConcurrentHashMap<>();

    /**
     * 创建新的会话
     * @return 会话ID
     */
    public String createSession(DManus dManus) {
        String sessionId = UUID.randomUUID().toString();
        sessionMap.put(sessionId, dManus);
        log.info("创建新会话，会话ID: {}", sessionId);
        return sessionId;
    }

    /**
     * 获取指定会话的DManus实例
     * @param sessionId 会话ID
     * @return DManus实例，如果会话不存在则返回null
     */
    public DManus getSession(String sessionId) {
        return sessionMap.get(sessionId);
    }

    /**
     * 终止指定会话
     * @param sessionId 会话ID
     * @return 是否成功终止
     */
    public boolean terminateSession(String sessionId) {
        DManus dManus = sessionMap.get(sessionId);
        if (dManus != null) {
            // 设置代理状态为已完成
            dManus.setAgentState(AgentState.FINISHED);
            // 从会话映射中移除
            sessionMap.remove(sessionId);
            log.info("终止会话，会话ID: {}", sessionId);
            return true;
        }
        log.warn("尝试终止不存在的会话，会话ID: {}", sessionId);
        return false;
    }

    /**
     * 检查会话是否存在
     * @param sessionId 会话ID
     * @return 会话是否存在
     */
    public boolean hasSession(String sessionId) {
        return sessionMap.containsKey(sessionId);
    }

    /**
     * 获取会话状态
     * @param sessionId 会话ID
     * @return 会话状态，如果会话不存在则返回null
     */
    public AgentState getSessionState(String sessionId) {
        DManus dManus = sessionMap.get(sessionId);
        return dManus != null ? dManus.getAgentState() : null;
    }

    /**
     * 获取所有活跃会话ID
     * @return 会话ID集合
     */
    public java.util.Set<String> getAllActiveSessionIds() {
        return sessionMap.keySet();
    }

    /**
     * 清理所有会话
     */
    public void clearAllSessions() {
        sessionMap.clear();
        log.info("已清理所有会话");
    }

    /**
     * 获取会话映射（用于智能创建会话）
     * @return 会话映射
     */
    public Map<String, DManus> getSessionMap() {
        return sessionMap;
    }
}