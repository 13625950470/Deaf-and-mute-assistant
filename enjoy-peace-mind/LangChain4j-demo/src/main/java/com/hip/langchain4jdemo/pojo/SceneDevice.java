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
 * 场景设备关联实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("scene_device")
public class SceneDevice implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关联ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 场景ID
     */
    private Integer sceneId;

    /**
     * 设备MAC地址
     */
    private String deviceMac;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 设备类型：esp32, light, curtain等
     */
    private String deviceType;

    /**
     * 执行顺序
     */
    private Integer orderIndex;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

}
