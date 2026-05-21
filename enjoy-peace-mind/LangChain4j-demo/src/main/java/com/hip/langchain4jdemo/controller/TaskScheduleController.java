package com.hip.langchain4jdemo.controller;

import com.hip.langchain4jdemo.pojo.TaskSchedule;
import com.hip.langchain4jdemo.service.TaskScheduleService;
import com.hip.langchain4jdemo.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 任务调度控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/schedules")
public class TaskScheduleController {

    @Autowired
    private TaskScheduleService taskScheduleService;

    /**
     * 获取用户调度列表
     */
    @GetMapping
    public Result<List<TaskSchedule>> getUserSchedules() {
        try {
            List<TaskSchedule> schedules = taskScheduleService.getUserSchedules();
            return Result.ok(schedules).message("获取调度列表成功");
        } catch (Exception e) {
            log.error("获取调度列表失败: {}", e.getMessage(), e);
            return Result.error("获取调度列表失败");
        }
    }

    /**
     * 获取场景调度列表
     */
    @GetMapping("/scene/{sceneId}")
    public Result<List<TaskSchedule>> getSceneSchedules(@PathVariable Integer sceneId) {
        try {
            List<TaskSchedule> schedules = taskScheduleService.getSceneSchedules(sceneId);
            return Result.ok(schedules).message("获取场景调度列表成功");
        } catch (Exception e) {
            log.error("获取场景调度列表失败: {}", e.getMessage(), e);
            return Result.error("获取场景调度列表失败");
        }
    }

    /**
     * 创建调度
     */
    @PostMapping
    public Result<TaskSchedule> createSchedule(@RequestBody TaskSchedule schedule) {
        try {
            TaskSchedule createdSchedule = taskScheduleService.createSchedule(schedule);
            return Result.ok(createdSchedule).message("创建调度成功");
        } catch (Exception e) {
            log.error("创建调度失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新调度
     */
    @PutMapping("/{id}")
    public Result<TaskSchedule> updateSchedule(@PathVariable Integer id, @RequestBody TaskSchedule schedule) {
        try {
            TaskSchedule updatedSchedule = taskScheduleService.updateSchedule(id, schedule);
            return Result.ok(updatedSchedule).message("更新调度成功");
        } catch (Exception e) {
            log.error("更新调度失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除调度
     */
    @DeleteMapping("/{id}")
    public Result<?> deleteSchedule(@PathVariable Integer id) {
        try {
            taskScheduleService.deleteSchedule(id);
            return Result.ok(null).message("删除调度成功");
        } catch (Exception e) {
            log.error("删除调度失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 切换调度状态
     */
    @PatchMapping("/{id}/status")
    public Result<TaskSchedule> toggleScheduleStatus(@PathVariable Integer id) {
        try {
            TaskSchedule schedule = taskScheduleService.toggleScheduleStatus(id);
            return Result.ok(schedule).message("切换调度状态成功");
        } catch (Exception e) {
            log.error("切换调度状态失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

}
