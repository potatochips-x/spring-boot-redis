package com.zzyl.aiagent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 配置类
 * <p>
 * 将 ChatClient 放入 Spring 容器，方便业务代码注入使用。
 * ChatClient 是 Spring AI 的核心入口，负责与大模型交互。
 * </p>
 */
@Configuration
public class SpringAIConfig {

    /**
     * 系统提示词：设定 AI 的角色与职责，每次请求都会由 ChatClient 自动带上
     */
    private static final String SYSTEM_PROMPT =
            "您是智慧养老院的问答助手，主要职责是解答与养老院服务相关的问题。";

    /**
     * 创建并返回一个 ChatClient 的 Spring Bean 实例。
     * <p>
     * 依次装配：
     * <ul>
     *     <li>defaultSystem：系统提示词，定义 AI 的角色</li>
     *     <li>SimpleLoggerAdvisor：把发给大模型的提示词和返回内容打印到日志，便于调试</li>
     *     <li>MessageChatMemoryAdvisor：会话记忆，自动拼接同一 conversationId 的历史消息</li>
     * </ul>
     * </p>
     *
     * @param openAiChatModel OpenAI 聊天模型（由 spring-ai-starter-model-openai 自动装配）
     * @param chatMemory      会话记忆存储（默认由 Spring AI 自动装配为内存实现）
     * @return ChatClient
     */
    @Bean
    public ChatClient chatClient(OpenAiChatModel openAiChatModel, ChatMemory chatMemory) {
        return ChatClient
                .builder(openAiChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }
}
