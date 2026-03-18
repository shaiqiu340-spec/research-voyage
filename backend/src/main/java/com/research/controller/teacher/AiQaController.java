
package com.research.controller.teacher;

import com.research.common.Result;
import com.research.entity.AiChatMessage;
import com.research.entity.AiChatSession;
import com.research.security.UserDetailsImpl;
import com.research.service.AiQaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "教师端 - AI 智能问答")
@RestController
@RequestMapping("/api/teacher/ai")
@RequiredArgsConstructor
public class AiQaController {

    private final AiQaService aiQaService;

    @Operation(summary = "AI 智能问答 (不保存历史)")
    @PostMapping("/ask")
    public Result<String> askQuestion(@RequestBody AskRequest request) {
        String answer = aiQaService.answerQuestion(request.getQuestion());
        return Result.success(answer, null);
    }

    @Operation(summary = "创建新会话")
    @PostMapping("/sessions")
    public Result<Long> createSession(
            @RequestBody CreateSessionRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Long sessionId = aiQaService.createSession(userDetails.getId(), request.getTitle());
        return Result.success(sessionId);
    }

    @Operation(summary = "获取会话列表")
    @GetMapping("/sessions")
    public Result<List<AiChatSession>> getUserSessions(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        List<AiChatSession> sessions = aiQaService.getUserSessions(userDetails.getId());
        return Result.success(sessions);
    }

    @Operation(summary = "获取会话消息记录")
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<AiChatMessage>> getSessionMessages(
            @PathVariable Long sessionId) {
        List<AiChatMessage> messages = aiQaService.getSessionMessages(sessionId);
        return Result.success(messages);
    }

    @Operation(summary = "在会话中提问")
    @PostMapping("/sessions/{sessionId}/ask")
    public Result<String> askInSession(
            @PathVariable Long sessionId,
            @RequestBody AskRequest request) {
        String answer = aiQaService.askInSession(sessionId, request.getQuestion());
        return Result.success(answer, null);
    }

    @Operation(summary = "删除会话")
    @DeleteMapping("/sessions/{sessionId}")
    public Result<String> deleteSession(@PathVariable Long sessionId) {
        aiQaService.deleteSession(sessionId);
        return Result.success("会话已删除", null);
    }

    @Operation(summary = "搜索相关文档")
    @GetMapping("/search")
    public Result<String> searchDocuments(
            @RequestParam String question,
            @RequestParam(defaultValue = "3") Integer limit) {
        String result = aiQaService.searchRelatedDocuments(question, limit);
        return Result.success(result, null);
    }

    @lombok.Data
    public static class AskRequest {
        private String question;
    }

    @lombok.Data
    public static class CreateSessionRequest {
        private String title;
    }
}
