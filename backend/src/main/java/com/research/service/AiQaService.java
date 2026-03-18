
package com.research.service;

import com.research.entity.AiChatMessage;
import com.research.entity.AiChatSession;

import java.util.List;

/**
 * AI 智能问答服务接口
 * 后续接入 Spring AI 实现基于文档库的智能问答
 */
public interface AiQaService {

    /**
     * 基于文档库进行智能问答
     * @param question 用户问题
     * @return 回答
     */
    String answerQuestion(String question);

    /**
     * 创建新会话
     * @param userId 用户ID
     * @param title 会话标题
     * @return 会话ID
     */
    Long createSession(Long userId, String title);

    /**
     * 获取用户会话列表
     * @param userId 用户ID
     * @return 会话列表
     */
    List<AiChatSession> getUserSessions(Long userId);

    /**
     * 获取会话消息记录
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<AiChatMessage> getSessionMessages(Long sessionId);

    /**
     * 在会话中提问
     * @param sessionId 会话ID
     * @param question 用户问题
     * @return 回答
     */
    String askInSession(Long sessionId, String question);

    /**
     * 删除会话
     * @param sessionId 会话ID
     */
    void deleteSession(Long sessionId);

    /**
     * 搜索相关文档
     * @param question 问题
     * @param limit 返回数量限制
     * @return 相关文档内容
     */
    String searchRelatedDocuments(String question, int limit);
}
