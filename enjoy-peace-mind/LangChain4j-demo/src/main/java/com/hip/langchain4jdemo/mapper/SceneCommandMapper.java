package com.hip.langchain4jdemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hip.langchain4jdemo.pojo.SceneCommand;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 场景控制指令Mapper
 */
@Mapper
public interface SceneCommandMapper extends BaseMapper<SceneCommand> {

    /**
     * 根据场景设备关联ID获取指令列表
     */
    @Select("SELECT * FROM scene_command WHERE scene_device_id = #{sceneDeviceId} ORDER BY id")
    List<SceneCommand> getCommandsBySceneDeviceId(Integer sceneDeviceId);

}
