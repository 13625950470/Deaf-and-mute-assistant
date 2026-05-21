package com.hip.langchain4jdemo.service;

import com.hip.langchain4jdemo.pojo.TaskSchedule;
import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.JobBuilder;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalTime;

/**
 * 调度服务类
 */
@Slf4j
@Service
public class SchedulingService {

    @Autowired
    private Scheduler scheduler;

    /**
     * 调度任务
     */
    public void scheduleTask(TaskSchedule schedule) {
        try {
            // 创建任务详情
            JobDataMap jobDataMap = new JobDataMap();
            jobDataMap.put("sceneId", schedule.getSceneId());
            jobDataMap.put("scheduleId", schedule.getId());

            JobDetail jobDetail = JobBuilder.newJob(SceneExecutionJob.class)
                    .withIdentity("sceneJob_" + schedule.getId(), "sceneGroup")
                    .usingJobData(jobDataMap)
                    .build();

            // 创建触发器
            CronTrigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("sceneTrigger_" + schedule.getId(), "sceneGroup")
                    .withSchedule(CronScheduleBuilder.cronSchedule(buildCronExpression(schedule)))
                    .build();

            // 调度任务
            scheduler.scheduleJob(jobDetail, trigger);
            log.info("任务调度成功 - 调度ID: {}, 表达式: {}", schedule.getId(), buildCronExpression(schedule));
        } catch (SchedulerException e) {
            log.error("任务调度失败 - 调度ID: {}, 错误: {}", schedule.getId(), e.getMessage(), e);
            throw new RuntimeException("任务调度失败", e);
        }
    }

    /**
     * 取消调度任务
     */
    public void unscheduleTask(TaskSchedule schedule) {
        try {
            // 移除触发器
            boolean removed = scheduler.unscheduleJob(TriggerKey.triggerKey("sceneTrigger_" + schedule.getId(), "sceneGroup"));
            if (removed) {
                // 移除任务
                scheduler.deleteJob(JobKey.jobKey("sceneJob_" + schedule.getId(), "sceneGroup"));
                log.info("任务取消调度成功 - 调度ID: {}", schedule.getId());
            } else {
                log.warn("任务触发器不存在 - 调度ID: {}", schedule.getId());
            }
        } catch (SchedulerException e) {
            log.error("任务取消调度失败 - 调度ID: {}, 错误: {}", schedule.getId(), e.getMessage(), e);
            throw new RuntimeException("任务取消调度失败", e);
        }
    }

    /**
     * 构建 Cron 表达式
     */
    private String buildCronExpression(TaskSchedule schedule) {
        LocalTime time = schedule.getTime();
        int second = 0;
        int minute = time.getMinute();
        int hour = time.getHour();

        if ("daily".equals(schedule.getScheduleType())) {
            // 每天执行: 秒 分 时 * * ?
            return String.format("%d %d %d * * ?", second, minute, hour);
        } else if ("weekly".equals(schedule.getScheduleType())) {
            // 每周执行: 秒 分 时 ? * 星期
            // 注意：Quartz 中星期从 1-7，1 是星期日，7 是星期六
            // 我们存储的是 1-7，1 是星期一，7 是星期日，需要转换
            String daysOfWeek = convertDaysOfWeek(schedule.getDaysOfWeek());
            return String.format("%d %d %d ? * %s", second, minute, hour, daysOfWeek);
        } else {
            throw new IllegalArgumentException("不支持的调度类型: " + schedule.getScheduleType());
        }
    }

    /**
     * 转换星期几格式
     * 从 1-7 (1=周一, 7=周日) 转换为 Quartz 格式 (1=周日, 7=周六)
     */
    private String convertDaysOfWeek(String daysOfWeek) {
        String[] days = daysOfWeek.split(",");
        StringBuilder quartzDays = new StringBuilder();

        for (int i = 0; i < days.length; i++) {
            int day = Integer.parseInt(days[i].trim());
            // 转换：1->2, 2->3, ..., 6->7, 7->1
            int quartzDay = day % 7 + 1;
            quartzDays.append(quartzDay);
            if (i < days.length - 1) {
                quartzDays.append(",");
            }
        }

        return quartzDays.toString();
    }

    /**
     * 初始化所有启用的调度任务
     */
    public void initializeSchedules() {
        try {
            // 清除所有现有任务
            scheduler.clear();
            log.info("清除现有任务");
        } catch (SchedulerException e) {
            log.error("清除现有任务失败: {}", e.getMessage(), e);
        }
    }

}
