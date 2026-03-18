
package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.research.entity.AiChatMessage;
import com.research.entity.AiChatSession;
import com.research.entity.Document;
import com.research.entity.Project;
import com.research.mapper.AiChatMessageMapper;
import com.research.mapper.AiChatSessionMapper;
import com.research.mapper.DocumentMapper;
import com.research.mapper.ProjectMapper;
import com.research.service.AiQaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * AI 智能问答服务实现类
 * 基于 Spring AI + Ollama + DeepSeek-R1 实现智能问答
 * 支持：
 * 1. 项目信息查询
 * 2. 文档资料库检索
 * 3. RAG 检索增强生成
 * 4. 会话管理和历史记录
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiQaServiceImpl implements AiQaService {

    private final DocumentMapper documentMapper;
    private final ProjectMapper projectMapper;
    private final ChatClient chatClient;
    private final AiChatSessionMapper aiChatSessionMapper;
    private final AiChatMessageMapper aiChatMessageMapper;

    @Override
    public String answerQuestion(String question) {
        try {
            log.info("接收到问题：{}", question);
            
            // 1. 判断问题类型，检索相关信息
            String context = buildContext(question);
            
            // 2. 构建 RAG 提示词
            String ragPrompt = buildRagPrompt(question, context);
            
            // 3. 调用 Ollama API 生成答案
            String response = chatClient.prompt()
                    .user(ragPrompt)
                    .call()
                    .content();
            
            log.info("AI 回答：{}", response);
            return response;
            
        } catch (Exception e) {
            log.error("AI 问答处理失败", e);
            return "抱歉，处理您的问题时出现了错误：" + e.getMessage();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createSession(Long userId, String title) {
        AiChatSession session = new AiChatSession();
        session.setUserId(userId);
        session.setTitle(title);
        aiChatSessionMapper.insert(session);
        return session.getId();
    }

    @Override
    public List<AiChatSession> getUserSessions(Long userId) {
        return aiChatSessionMapper.selectList(
            new LambdaQueryWrapper<AiChatSession>()
                .eq(AiChatSession::getUserId, userId)
                .orderByDesc(AiChatSession::getCreateTime)
        );
    }

    @Override
    public List<AiChatMessage> getSessionMessages(Long sessionId) {
        return aiChatMessageMapper.selectList(
            new LambdaQueryWrapper<AiChatMessage>()
                .eq(AiChatMessage::getSessionId, sessionId)
                .orderByAsc(AiChatMessage::getCreateTime)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String askInSession(Long sessionId, String question) {
        // 1. 保存用户问题
        AiChatMessage userMsg = new AiChatMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setRole("user");
        userMsg.setContent(question);
        aiChatMessageMapper.insert(userMsg);

        // 2. 获取 AI 回答
        String answer = answerQuestion(question);

        // 3. 保存 AI 回答
        AiChatMessage aiMsg = new AiChatMessage();
        aiMsg.setSessionId(sessionId);
        aiMsg.setRole("ai");
        aiMsg.setContent(answer);
        aiChatMessageMapper.insert(aiMsg);

        return answer;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId) {
        // 删除会话消息
        aiChatMessageMapper.delete(
            new LambdaQueryWrapper<AiChatMessage>()
                .eq(AiChatMessage::getSessionId, sessionId)
        );
        // 删除会话
        aiChatSessionMapper.deleteById(sessionId);
    }

    @Override
    public String searchRelatedDocuments(String question, int limit) {
        // 使用关键词匹配检索相关文档
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> 
            w.like(Document::getTitle, question)
             .or()
             .like(Document::getContent, question)
        );
        wrapper.last("LIMIT " + limit);
        
        List<Document> documents = documentMapper.selectList(wrapper);
        
        if (documents.isEmpty()) {
            return "未找到相关文档";
        }
        
        StringBuilder result = new StringBuilder();
        result.append("找到 ").append(documents.size()).append(" 篇相关文档：\n\n");
        
        for (Document doc : documents) {
            result.append("📄 文档：").append(doc.getTitle()).append("\n");
            if (doc.getCategory() != null) {
                result.append("   分类：").append(doc.getCategory()).append("\n");
            }
            if (doc.getContent() != null && !doc.getContent().isEmpty()) {
                String preview = doc.getContent().length() > 200 
                    ? doc.getContent().substring(0, 200) + "..." 
                    : doc.getContent();
                result.append("   预览：").append(preview).append("\n");
            }
            result.append("---\n");
        }
        
        return result.toString();
    }
    
    /**
     * 根据问题类型构建上下文信息
     */
    private String buildContext(String question) {
        StringBuilder context = new StringBuilder();
        
        // 检索项目相关信息
        if (question.contains("项目") || question.contains("课题") || question.contains("经费") || 
            question.contains("进度") || question.contains("成员")) {
            List<Project> projects = projectMapper.selectList(new LambdaQueryWrapper<>());
            if (!projects.isEmpty()) {
                context.append("【项目信息】\n");
                for (Project project : projects) {
                    context.append("- ")
                          .append(project.getProjectName())
                          .append(" (负责人：").append(project.getLeaderName() != null ? project.getLeaderName() : "未知")
                          .append(", 状态：").append(getStatusText(project.getStatus()))
                          .append(", 进度：").append(project.getProgress()).append("%")
                          .append(", 预算：").append(project.getBudget())
                          .append(", 已用：").append(project.getUsedBudget())
                          .append(")\n");
                }
                context.append("\n");
            }
        }
        
        // 检索文档相关信息
        if (question.contains("文档") || question.contains("资料") || question.contains("文件") || 
            question.contains("报告") || question.contains("论文")) {
            List<Document> documents = documentMapper.selectList(
                new LambdaQueryWrapper<Document>()
                    .orderByDesc(Document::getCreateTime)
                    .last("LIMIT 10")
            );
            if (!documents.isEmpty()) {
                context.append("【文档资料】\n");
                for (Document doc : documents) {
                    context.append("- ")
                          .append(doc.getTitle())
                          .append(" (分类：").append(doc.getCategory() != null ? doc.getCategory() : "未分类")
                          .append(", 上传时间：").append(doc.getCreateTime())
                          .append(")\n");
                }
                context.append("\n");
            }
        }
        
        return context.toString();
    }
    
    /**
     * 构建 RAG 提示词
     */
    private String buildRagPrompt(String question, String context) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("你是一个科研项目管理系统的智能助手。\n");
        prompt.append("请根据以下上下文信息回答用户的问题。\n");
        prompt.append("如果上下文中没有相关信息，请基于你的知识回答，并说明信息来源。\n\n");
        
        if (!context.isEmpty()) {
            prompt.append("【上下文信息】\n");
            prompt.append(context);
            prompt.append("\n");
        }
        
        prompt.append("【用户问题】\n");
        prompt.append(question);
        prompt.append("\n\n");
        prompt.append("请用中文回答，保持简洁明了。\n");
        
        return prompt.toString();
    }
    
    /**
     * 获取项目状态文本
     */
    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "未开始";
            case 1 -> "进行中";
            case 2 -> "已结题";
            case 3 -> "已终止";
            default -> "未知";
        };
    }
}
