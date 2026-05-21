package com.hip.langchain4jdemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hip.langchain4jdemo.pojo.Scene;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 场景Mapper
 */
@Mapper
public interface SceneMapper extends BaseMapper<Scene> {

    /**
     * 获取推荐场景列表
     */
    @Select("SELECT * FROM scene WHERE is_recommended = 1 AND status = 1 ORDER BY id")
    List<Scene> getRecommendedScenes();

    /**
     * 获取用户场景列表
     */
    @Select("SELECT * FROM scene WHERE user_id = #{userId} AND status = 1 ORDER BY created_at DESC")
    List<Scene> getUserScenes(Integer userId);

}
