package com.zzyl.aiagent.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zzyl.aiagent.config.DifyProperties;
import com.zzyl.aiagent.service.DifyClient;
import com.zzyl.common.annotation.Anonymous;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * AI 健康咨询 Controller
 * <p>
 * 采用 SSE（Server-Sent Events）流式返回大模型结果：模型每生成一段文字就推送给浏览器，
 * 页面可以边接收边渲染，不用等整段回答生成完，交互体验更好。
 * </p>
 */
@RestController
@RequestMapping("/aiconsult/virtualagent")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    /**
     * 与 application.yml 中未配置密钥时的占位值保持一致，
     * 用于区分“真的配置了密钥”和“仅为了避免启动失败而填的占位值”。
     */
    private static final String PLACEHOLDER_API_KEY = "sk-zzyl-ai-key-not-configured";

    private static final String NOT_CONFIGURED_TIP =
            "小智尚未配置大模型密钥，暂时无法回答。请设置环境变量 DASHSCOPE_API_KEY 后重启后端，"
                    + "或在 application.yml 中填写 spring.ai.openai.api-key。";

    private static final String ERROR_TIP = "小智开小差了，暂时无法回答，请稍后重试。";

    /** 未传 chatId 时使用的默认会话 id */
    private static final String DEFAULT_CONVERSATION_ID = "default";

    /** SSE 数据分片序列化用 */
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Autowired
    private ChatClient chatClient;

    /** 当前生效的密钥，由 application.yml 注入（可能来自环境变量 DASHSCOPE_API_KEY） */
    @Value("${spring.ai.openai.api-key:}")
    private String apiKey;

    @Autowired
    private DifyProperties difyProperties;

    @Autowired
    private DifyClient difyClient;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 流式对话接口（SSE）
     * <p>
     * 返回 Flux，Spring MVC 会以 text/event-stream 持续向浏览器推送：
     * 每个元素写成一个 {@code data:} 事件，前端按行解析、逐段追加到气泡里。
     * </p>
     *
     * @param prompt 用户提示词
     * @param chatId 会话 id（前端每次新建对话生成一个，用于隔离不同会话的聊天记忆）
     * @return 流式文本片段
     */
    @Anonymous
    @GetMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chat(@RequestParam(name = "prompt", required = false) String prompt,
                                              @RequestParam(name = "chatId", required = false) String chatId) {
        if (!StringUtils.hasText(prompt)) {
            return Flux.just(sse("请输入您的问题。"));
        }
        // 配置了 Dify 智能体时优先走 Dify（知识库问答）
        if (difyProperties.isReady()) {
            return difyChat(prompt, chatId);
        }
        if (!isAiConfigured()) {
            return Flux.just(sse(NOT_CONFIGURED_TIP));
        }

        String conversationId = StringUtils.hasText(chatId) ? chatId : DEFAULT_CONVERSATION_ID;

        return chatClient.prompt()
                .user(prompt)
                // 把会话 id 传给 MessageChatMemoryAdvisor，同一个 chatId 的历史消息会被自动拼接进提示词
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .stream()
                .content()
                .map(this::sse)
                .onErrorResume(e -> {
                    // 密钥错误、模型不存在、网络异常等都会走到这里，避免把堆栈直接抛给前端
                    log.error("小智健康流式调用大模型失败，conversationId={}", conversationId, e);
                    return Flux.just(sse(ERROR_TIP));
                });
    }

    /**
     * 走 Dify 智能体：流式转发回答，同时保存到本地历史表，保持原有历史记录功能
     */
    private Flux<ServerSentEvent<String>> difyChat(String prompt, String chatId) {
        String conversationId = StringUtils.hasText(chatId) ? chatId : DEFAULT_CONVERSATION_ID;
        String difyConversationId = loadDifyConversation(conversationId);
        StringBuilder answer = new StringBuilder();
        AtomicReference<String> currentDifyId = new AtomicReference<>(difyConversationId);

        return difyClient.stream(prompt, conversationId, difyConversationId)
                .map(chunk -> {
                    if (StringUtils.hasText(chunk.conversationId())) {
                        currentDifyId.set(chunk.conversationId());
                    }
                    return chunk;
                })
                .filter(chunk -> "message".equals(chunk.event()) || "agent_message".equals(chunk.event()))
                .filter(chunk -> StringUtils.hasText(chunk.answer()))
                .map(chunk -> {
                    answer.append(chunk.answer());
                    return sse(chunk.answer());
                })
                .doOnComplete(() -> saveDifyResult(conversationId, prompt, answer.toString(), currentDifyId.get()))
                .onErrorResume(e -> {
                    log.error("调用 Dify 智能体失败，conversationId={}", conversationId, e);
                    return Flux.just(sse("小智暂时无法连接知识库，请稍后重试。"));
                });
    }

    /** 查询本地保存的 Dify 会话 id */
    private String loadDifyConversation(String chatId) {
        try {
            return jdbcTemplate.queryForObject(
                    "select conversation_id from ai_dify_conversation where chat_id = ?", String.class, chatId);
        } catch (Exception e) {
            return null;
        }
    }

    /** 保存问答历史（供左侧历史记录使用）并更新 Dify 会话映射 */
    private void saveDifyResult(String chatId, String question, String answer, String difyConversationId) {
        try {
            jdbcTemplate.update(
                    "insert into SPRING_AI_CHAT_MEMORY (conversation_id, content, type, `timestamp`) values (?, ?, 'USER', now())",
                    chatId, question);
            if (StringUtils.hasText(answer)) {
                jdbcTemplate.update(
                        "insert into SPRING_AI_CHAT_MEMORY (conversation_id, content, type, `timestamp`) values (?, ?, 'ASSISTANT', now())",
                        chatId, answer);
            }
            if (StringUtils.hasText(difyConversationId)) {
                jdbcTemplate.update(
                        "insert into ai_dify_conversation (chat_id, conversation_id, update_time) values (?, ?, now()) "
                                + "on duplicate key update conversation_id = values(conversation_id), update_time = now()",
                        chatId, difyConversationId);
            }
        } catch (Exception e) {
            log.warn("保存 Dify 问答历史失败，chatId={}", chatId, e);
        }
    }

    /**
     * 把一段文本包装成 SSE 事件。
     * <p>
     * data 使用 {@code {"event":"message","answer":"..."}} 的 JSON 格式：
     * 一是前端页面本来就是按这个格式解析的；二是 JSON 会把换行转义成 \n，
     * 避免模型回答里的换行在 SSE 里被拆成多行 data 而丢失。
     * </p>
     */
    private ServerSentEvent<String> sse(String content) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("event", "message");
        payload.put("answer", content == null ? "" : content);
        String json;
        try {
            json = OBJECT_MAPPER.writeValueAsString(payload);
        } catch (Exception e) {
            // 理论上不会发生；兜底退化为纯文本
            json = content;
        }
        return ServerSentEvent.<String>builder(json).event("message").build();
    }

    /**
     * 是否已配置可用的大模型密钥
     */
    private boolean isAiConfigured() {
        return StringUtils.hasText(apiKey) && !PLACEHOLDER_API_KEY.equals(apiKey.trim());
    }
}
