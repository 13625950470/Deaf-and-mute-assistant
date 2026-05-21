package com.hip.langchain4jdemo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hip.langchain4jdemo.pojo.Data;
import com.hip.langchain4jdemo.service.DataService;
import com.hip.langchain4jdemo.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@CrossOrigin
@RestController
@RequestMapping("/data")
@Tag(name = "data", description = "数据相关接口")
public class DataController {

    @Autowired
    private DataService dataService;

    /**
     * 获取最后一条数据
     */
    @GetMapping
    @Operation(summary = "获取最后一条数据")
    public Result getLastData() {
        return Result.ok(dataService.getOne(new LambdaQueryWrapper<Data>()
                .orderByDesc(Data::getId)
                .last("LIMIT 1")));
    }

    /**
     * 获取最后 limit 条数据
     */
    @GetMapping("/last")
    @Operation(summary = "获取最近 limit 条数据")
    public Result getLastNData(@RequestParam(value = "limit", defaultValue = "20") int limit) {
        if (limit <= 0) limit = 20;
        return Result.ok(dataService.list(new LambdaQueryWrapper<Data>()
                .orderByDesc(Data::getId)
                .last("LIMIT " + limit)));
    }

    /**
     * 分页查询
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询数据")
    public Result getPageData(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String macaddress,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
            LocalDateTime startTime,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
            LocalDateTime endTime) {

        Page<Data> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Data> queryWrapper = new LambdaQueryWrapper<>();

        if (macaddress != null && !macaddress.isEmpty()) {
            queryWrapper.eq(Data::getMacaddress, macaddress);
        }
        if (startTime != null) {
            queryWrapper.ge(Data::getUtcdate, startTime);
        }
        if (endTime != null) {
            queryWrapper.le(Data::getUtcdate, endTime);
        }

        queryWrapper.orderByDesc(Data::getId);
        dataService.page(page, queryWrapper);
        return Result.ok(page);
    }

    /**
     * 新增一条数据
     */
    @PostMapping
    @Operation(summary = "新增数据")
    public Result addData(@RequestBody Data data) {
        boolean saved = dataService.save(data);
        return saved ? Result.ok("新增成功") : Result.error("新增失败");
    }

    /**
     * 修改数据
     */
    @PutMapping
    @Operation(summary = "修改数据")
    public Result updateData(@RequestBody Data data) {
        if (data.getId() == null) {
            return Result.error("ID不能为空");
        }
        boolean updated = dataService.updateById(data);
        return updated ? Result.ok("修改成功") : Result.error("修改失败");
    }

    /**
     * 删除数据
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除数据")
    public Result deleteData(@PathVariable Integer id) {
        boolean removed = dataService.removeById(id);
        return removed ? Result.ok("删除成功") : Result.error("删除失败");
    }

    /**
     * 根据设备 MAC 地址获取最后一条数据
     */
    @GetMapping("/mac")
    @Operation(summary = "根据 MAC 地址获取最后一条数据")
    public Result getLastDataByMac(@RequestParam String macaddress) {
        if (macaddress == null || macaddress.trim().isEmpty()) {
            return Result.error("MAC 地址不能为空");
        }

        Data lastData = dataService.getOne(new LambdaQueryWrapper<Data>()
                .eq(Data::getMacaddress, macaddress.trim())
                .orderByDesc(Data::getId)
                .last("LIMIT 1")
        );

        if (lastData == null) {
            return Result.error("未找到该设备的数据");
        }

        return Result.ok(lastData);
    }
}