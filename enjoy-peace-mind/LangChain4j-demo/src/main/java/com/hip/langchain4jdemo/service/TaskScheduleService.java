package com.hip.langchain4jdemo.service;

import com.hip.langchain4jdemo.mapper.TaskScheduleMapper;
import com.hip.langchain4jdemo.mapper.SceneMapper;
import com.hip.langchain4jdemo.pojo.TaskSchedule;
import com.hip.langchain4jdemo.pojo.Scene;
import com.hip.langchain4jdemo.context.BaseContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 任务调度服务类
 */
@Slf4j
@Service
public class TaskScheduleService {

    @Autowired
    private TaskScheduleMapper taskScheduleMapper;

    @Autowired
    private SceneMapper sceneMapper;

    @Autowired
    private SchedulingService schedulingService;

    /**
     * 获取用户调度列表
     */
    public List<TaskSchedule> getUserSchedules() {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("获取用户调度列表 - 用户ID: {}", userId);
        return taskScheduleMapper.getUserSchedules(userId);
    }

    /**
     * 获取场景调度列表
     */
    public List<TaskSchedule> getSceneSchedules(Integer sceneId) {
        log.info("获取场景调度列表 - 场景ID: {}", sceneId);
        return taskScheduleMapper.getSceneSchedules(sceneId);
    }

    /**
     * 创建调度
     */
    @Transactional
    public TaskSchedule createSchedule(TaskSchedule schedule) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("创建调度 - 场景ID: {}, 类型: {}", schedule.getSceneId(), schedule.getScheduleType());

        // 验证场景是否存在且属于当前用户
        Scene scene = sceneMapper.selectById(schedule.getSceneId());
        if (scene == null) {
            throw new IllegalArgumentException("场景不存在");
        }
        if (scene.getUserId() != 0 && !scene.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权为此场景创建调度");
        }

        // 验证调度参数
        validateSchedule(schedule);

        // 设置用户ID和默认值
        schedule.setUserId(userId);
        schedule.setStatus(true);

        // 保存调度
        taskScheduleMapper.insert(schedule);
        log.info("调度创建成功 - 调度ID: {}", schedule.getId());

        // 调度任务
        schedulingService.scheduleTask(schedule);

        return schedule;
    }

    /**
     * 更新调度
     */
    @Transactional
    public TaskSchedule updateSchedule(Integer scheduleId, TaskSchedule schedule) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("更新调度 - 调度ID: {}", scheduleId);

        // 验证调度是否存在且属于当前用户
        TaskSchedule existingSchedule = taskScheduleMapper.selectById(scheduleId);
        if (existingSchedule == null) {
            throw new IllegalArgumentException("调度不存在");
        }
        if (!existingSchedule.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改此调度");
        }

        // 验证场景是否存在且属于当前用户
        Scene scene = sceneMapper.selectById(schedule.getSceneId());
        if (scene == null) {
            throw new IllegalArgumentException("场景不存在");
        }
        if (scene.getUserId() != 0 && !scene.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权为此场景创建调度");
        }

        // 验证调度参数
        validateSchedule(schedule);

        // 更新调度
        schedule.setId(scheduleId);
        schedule.setUserId(userId);
        taskScheduleMapper.updateById(schedule);
        log.info("调度更新成功 - 调度ID: {}", scheduleId);

        // 重新调度任务
        schedulingService.unscheduleTask(existingSchedule);
        if (schedule.getStatus()) {
            schedulingService.scheduleTask(schedule);
        }

        return taskScheduleMapper.selectById(scheduleId);
    }

    /**
     * 删除调度
     */
    @Transactional
    public void deleteSchedule(Integer scheduleId) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("删除调度 - 调度ID: {}, 用户ID: {}", scheduleId, userId);

        // 验证调度是否存在且属于当前用户
        TaskSchedule schedule = taskScheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new IllegalArgumentException("调度不存在");
        }
        if (!schedule.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权删除此调度");
        }

        // 取消调度任务
        schedulingService.unscheduleTask(schedule);

        // 删除调度
        taskScheduleMapper.deleteById(scheduleId);
        log.info("调度删除成功 - 调度ID: {}", scheduleId);
    }

    /**
     * 切换调度状态
     */
    @Transactional
    public TaskSchedule toggleScheduleStatus(Integer scheduleId) {
        Long userIdLong = BaseContext.getCurrentId();
        if (userIdLong == null) {
            throw new IllegalStateException("未找到当前用户ID，请先登录");
        }
        Integer userId = userIdLong.intValue();
        log.info("切换调度状态 - 调度ID: {}", scheduleId);

        // 验证调度是否存在且属于当前用户
        TaskSchedule schedule = taskScheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new IllegalArgumentException("调度不存在");
        }
        if (!schedule.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权修改此调度");
        }

        // 切换状态
        schedule.setStatus(!schedule.getStatus());
        taskScheduleMapper.updateById(schedule);
        log.info("调度状态切换成功 - 调度ID: {}, 新状态: {}", scheduleId, schedule.getStatus());

        // 更新任务调度
        if (schedule.getStatus()) {
            schedulingService.scheduleTask(schedule);
        } else {
            schedulingService.unscheduleTask(schedule);
        }

        return schedule;
    }

    /**
     * 验证调度参数
     */
    private void validateSchedule(TaskSchedule schedule) {
        if (schedule.getScheduleType() == null || (!"daily".equals(schedule.getScheduleType()) && !"weekly".equals(schedule.getScheduleType()))) {
            throw new IllegalArgumentException("调度类型必须是daily或weekly");
        }

        if (schedule.getTime() == null) {
            throw new IllegalArgumentException("执行时间不能为空");
        }

        if ("weekly".equals(schedule.getScheduleType())) {
            if (schedule.getDaysOfWeek() == null || schedule.getDaysOfWeek().isEmpty()) {
                throw new IllegalArgumentException("每周调度必须指定星期几");
            }
        }
    }

    /**
     * 获取启用的调度列表
     */
    public List<TaskSchedule> getEnabledSchedules() {
        log.info("获取启用的调度列表");
        return taskScheduleMapper.getEnabledSchedules();
    }

}
