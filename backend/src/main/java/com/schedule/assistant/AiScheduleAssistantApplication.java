// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/AiScheduleAssistantApplication.java ====================
package com.schedule.assistant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.mybatis.spring.annotation.MapperScan;

/**
 * AI智能日程管理助手 - 启动类
 */
@SpringBootApplication
@EnableScheduling  // 启用定时任务支持
@MapperScan("com.schedule.assistant.mapper")
public class AiScheduleAssistantApplication {

    public static void main(String[] args) {

        SpringApplication.run(AiScheduleAssistantApplication.class, args);
        System.out.println("  AI智能日程管理助手 启动完成！");

    }
}
