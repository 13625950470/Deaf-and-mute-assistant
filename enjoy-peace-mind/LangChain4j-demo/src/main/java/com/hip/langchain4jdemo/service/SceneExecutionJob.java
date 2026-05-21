package com.hip.langchain4jdemo.service;

import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;

/**
 * 场景执行任务类
 */
@Slf4j
@Component
@DisallowConcurrentExecution
public class SceneExecutionJob implements Job {

    @Autowired
    private SceneService sceneService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap dataMap = context.getMergedJobDataMap();
        Integer sceneId = dataMap.getInt("sceneId");
        Integer scheduleId = dataMap.getInt("scheduleId");

        log.info("执行场景任务 - 场景ID: {}, 调度ID: {}", sceneId, scheduleId);

        try {
            // 执行场景
            String result = sceneService.executeScene(sceneId);
            log.info("场景执行结果: {}", result);
        } catch (Exception e) {
            log.error("场景执行失败 - 场景ID: {}, 错误: {}", sceneId, e.getMessage(), e);
            throw new JobExecutionException(e);
        }
    }

}
