-- Spring AI JDBC 会话记忆表（MySQL 版）
-- 官方 1.0.0 的 spring-ai-model-chat-memory-repository-jdbc 只带了 postgresql/sqlserver/hsqldb/mariadb 脚本，
-- 没有 schema-mysql.sql，所以这里自己提供一份，并配到 spring.ai.chat.memory.repository.jdbc.schema。
-- 脚本可重复执行（IF NOT EXISTS）。
--
-- 与官方脚本的差异：多了自增主键 id，用于 /ai/history 接口按写入顺序稳定排序
-- （官方只有秒级 timestamp，同一秒内的用户/AI 消息会并列）。
CREATE TABLE IF NOT EXISTS SPRING_AI_CHAT_MEMORY (
    id BIGINT NOT NULL AUTO_INCREMENT,
    conversation_id VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(10) NOT NULL,
    `timestamp` TIMESTAMP NOT NULL,
    CONSTRAINT TYPE_CHECK CHECK (type IN ('USER', 'ASSISTANT', 'SYSTEM', 'TOOL')),
    PRIMARY KEY (id),
    KEY SPRING_AI_CHAT_MEMORY_CONVERSATION_ID_TIMESTAMP_IDX (conversation_id, `timestamp`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Dify 会话映射：本地 chatId -> Dify 会话 id
CREATE TABLE IF NOT EXISTS ai_dify_conversation (
    chat_id VARCHAR(100) NOT NULL,
    conversation_id VARCHAR(100) DEFAULT NULL,
    update_time DATETIME DEFAULT NULL,
    PRIMARY KEY (chat_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Dify 会话映射';
