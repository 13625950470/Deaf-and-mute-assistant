package com.hip.langchain4jdemo.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hip.langchain4jdemo.pojo.Data;
import com.hip.langchain4jdemo.service.DataService;
import com.hip.langchain4jdemo.mapper.DataMapper;
import org.springframework.stereotype.Service;

/**
* @author 87502
* @description 针对表【data(数据表)】的数据库操作Service实现
* @createDate 2025-11-24 10:10:33
*/
@Service
public class DataServiceImpl extends ServiceImpl<DataMapper, Data> implements DataService{

}




