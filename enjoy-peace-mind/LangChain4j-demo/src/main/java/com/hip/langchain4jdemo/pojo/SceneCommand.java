package com.hip.langchain4jdemo.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 场景控制指令实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("scene_command")
public class SceneCommand implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 指令ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 场景设备关联ID
     */
    private Integer sceneDeviceId;

    /**
     * 指令类型：tts, steering, trafficlight, rgb等
     */
    private String commandType;

    /**
     * 指令值，JSON格式
     */
    private String commandValue;

    /**
     * 执行延迟(毫秒)
     */
    private Integer delayMs;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

}
