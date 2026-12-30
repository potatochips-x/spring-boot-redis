package com.zzyl.aiagent.controller;

import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AI 会话历史接口
 * <p>
 * 会话记忆由 Spring AI 的 JdbcChatMemoryRepository 持久化在 SPRING_AI_CHAT_MEMORY 表中，
 * 这里按前端约定的协议把它暴露出来，刷新页面后左侧“历史记录”就能重新加载：
 * <ul>
 *     <li>GET /ai/history/{type}：返回该业务类型下的会话 id 列表（按最近消息倒序），id 不带 "chat:" 前缀</li>
 *     <li>GET /ai/history/{type}/{id}：返回该会话的消息列表（只含 USER / ASSISTANT）</li>
 * </ul>
 * 前端会用 {@code chat:} + id 组成 conversationId 再发给 /aiconsult/virtualagent/chat，所以这里返回的 id 要去掉前缀。
 * </p>
 */
@RestController
@RequestMapping("/ai/history")
public class AiHistoryController {

    /** Spring AI JDBC 会话记忆表 */
    private static final String TABLE = "SPRING_AI_CHAT_MEMORY";

    /** 业务类型只允许字母、数字、下划线、中划线，避免拼进 LIKE 时被注入通配符 */
    private static final Pattern TYPE_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,32}$");

    private final JdbcTemplate jdbcTemplate;

    public AiHistoryController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 查询某业务类型下的会话 id 列表（按最近一条消息倒序）
     *
     * @param type 业务类型：chat 聊天对话 / service 智能客服 / pdf PDF 智能体
     * @return 不带业务前缀的会话 id 列表
     */
    @GetMapping("/{type}")
    public List<String> list(@PathVariable("type") String type) {
        if (!TYPE_PATTERN.matcher(type).matches()) {
            return Collections.emptyList();
        }
        String prefix = type + ":";
        List<String> ids = jdbcTemplate.queryForList(
                "select conversation_id from " + TABLE
                        + " where conversation_id like ?"
                        + " group by conversation_id"
                        + " order by max(id) desc",
                String.class, prefix + "%");
        return ids.stream().map(id -> id.substring(prefix.length())).toList();
    }

    /**
     * 查询某个会话的消息列表（按写入顺序，只返回用户与 AI 的消息）
     *
     * @param type 业务类型
     * @param id   不带业务前缀的会话 id
     * @return 消息列表
     */
    @GetMapping("/{type}/{id}")
    public List<ChatMessage> messages(@PathVariable("type") String type, @PathVariable("id") String id) {
        if (!TYPE_PATTERN.matcher(type).matches()) {
            return Collections.emptyList();
        }
        return jdbcTemplate.query(
                "select type, content from " + TABLE
                        + " where conversation_id = ? and type in ('USER', 'ASSISTANT')"
                        + " order by id",
                (rs, rowNum) -> new ChatMessage(rs.getString("type"), rs.getString("content")),
                type + ":" + id);
    }

    /**
     * 返回给前端的消息结构，前端按 role 是否包含 user 区分用户/AI
     */
    public record ChatMessage(String role, String content) {
    }
}
