package com.hip.langchain4jdemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hip.langchain4jdemo.pojo.TaskSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 任务调度Mapper
 */
@Mapper
public interface TaskScheduleMapper extends BaseMapper<TaskSchedule> {

    /**
     * 获取用户的调度列表
     */
    @Select("SELECT * FROM task_schedule WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<TaskSchedule> getUserSchedules(Integer userId);

    /**
     * 获取场景的调度列表
     */
    @Select("SELECT * FROM task_schedule WHERE scene_id = #{sceneId} ORDER BY created_at DESC")
    List<TaskSchedule> getSceneSchedules(Integer sceneId);

    /**
     * 获取启用的调度列表
     */
    @Select("SELECT * FROM task_schedule WHERE status = 1 ORDER BY created_at DESC")
    List<TaskSchedule> getEnabledSchedules();

}
