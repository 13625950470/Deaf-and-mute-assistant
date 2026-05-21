package com.hip.langchain4jdemo.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 任务调度实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("task_schedule")
public class TaskSchedule implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 调度ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 场景ID
     */
    private Integer sceneId;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 调度类型：daily-每天，weekly-每周
     */
    private String scheduleType;

    /**
     * 执行时间
     */
    private LocalTime time;

    /**
     * 星期几（逗号分隔，如：1,2,3表示周一、周二、周三）
     */
    private String daysOfWeek;

    /**
     * 状态：1-启用，0-禁用
     */
    private Boolean status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

}
