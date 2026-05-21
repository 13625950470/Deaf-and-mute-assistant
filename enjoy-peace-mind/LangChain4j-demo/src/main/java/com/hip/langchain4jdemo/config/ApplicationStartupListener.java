package com.hip.langchain4jdemo.config;

import com.hip.langchain4jdemo.pojo.TaskSchedule;
import com.hip.langchain4jdemo.service.SchedulingService;
import com.hip.langchain4jdemo.service.TaskScheduleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 应用启动监听器，用于初始化调度任务
 */
@Slf4j
@Component
public class ApplicationStartupListener {

    @Autowired
    private TaskScheduleService taskScheduleService;

    @Autowired
    private SchedulingService schedulingService;

    /**
     * 应用启动后初始化调度任务
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initializeSchedules() {
        log.info("开始初始化调度任务...");

        try {
            // 首先清除现有任务
            schedulingService.initializeSchedules();

            // 获取所有启用的调度任务
            List<TaskSchedule> enabledSchedules = taskScheduleService.getEnabledSchedules();
            log.info("找到 {} 个启用的调度任务", enabledSchedules.size());

            // 重新调度每个任务
            for (TaskSchedule schedule : enabledSchedules) {
                try {
                    schedulingService.scheduleTask(schedule);
                    log.info("初始化调度任务成功 - 调度ID: {}, 场景ID: {}", schedule.getId(), schedule.getSceneId());
                } catch (Exception e) {
                    log.error("初始化调度任务失败 - 调度ID: {}, 错误: {}", schedule.getId(), e.getMessage(), e);
                }
            }

            log.info("调度任务初始化完成");
        } catch (Exception e) {
            log.error("初始化调度任务时发生错误: {}", e.getMessage(), e);
        }
    }

}
