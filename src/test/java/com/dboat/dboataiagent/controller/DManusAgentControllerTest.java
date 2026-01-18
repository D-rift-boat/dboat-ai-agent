package com.dboat.dboataiagent.controller;

import com.dboat.dboataiagent.agent.model.AgentState;
import com.dboat.dboataiagent.session.DManusSessionManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DManusAgentController 测试类
 */
@SpringBootTest
public class DManusAgentControllerTest {

    @Autowired
    private DManusSessionManager sessionManager;

    @Test
    public void testSessionManagement() {
        // 测试会话创建
        String sessionId = sessionManager.createSession(null);
        assertNotNull(sessionId);
        assertTrue(sessionManager.hasSession(sessionId));

        // 测试会话状态
        AgentState state = sessionManager.getSessionState(sessionId);
        assertNotNull(state);

        // 测试会话终止
        boolean terminated = sessionManager.terminateSession(sessionId);
        assertTrue(terminated);
        assertFalse(sessionManager.hasSession(sessionId));
    }
}