package com.hip.langchain4jdemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hip.langchain4jdemo.pojo.SceneDevice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 场景设备关联Mapper
 */
@Mapper
public interface SceneDeviceMapper extends BaseMapper<SceneDevice> {

    /**
     * 根据场景ID获取设备列表
     */
    @Select("SELECT * FROM scene_device WHERE scene_id = #{sceneId} ORDER BY order_index")
    List<SceneDevice> getDevicesBySceneId(Integer sceneId);

}
