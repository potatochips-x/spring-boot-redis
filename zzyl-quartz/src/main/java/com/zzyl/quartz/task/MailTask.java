package com.zzyl.quartz.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/**
 * 邮件定时任务
 * <p>
 * 定时任务调用目标：{@code mailTask.sendSimpleMail()}
 * </p>
 */
@Component("mailTask")
public class MailTask {

    private static final Logger log = LoggerFactory.getLogger(MailTask.class);

    /** 发件邮箱，必须与 application.yml 中 spring.mail.username 一致，否则 QQ 邮箱会拒绝发信 */
    private static final String FROM = "3315594078@qq.com";

    /** 收件邮箱（演示用，先发给自己） */
    private static final String TO = "3315594078@qq.com";

    @Autowired
    private JavaMailSender javaMailSender;

    /**
     * 定时发送文本邮件
     */
    public void sendSimpleMail() {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(FROM);
        message.setTo(TO);
        message.setSubject("测试标题");
        message.setText("测试正文内容");
        javaMailSender.send(message);
        log.info("定时邮件发送成功：{} -> {}", FROM, TO);
    }
}
