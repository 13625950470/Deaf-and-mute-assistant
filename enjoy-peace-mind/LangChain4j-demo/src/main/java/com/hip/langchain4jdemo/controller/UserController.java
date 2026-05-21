package com.hip.langchain4jdemo.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hip.langchain4jdemo.context.BaseContext;
import com.hip.langchain4jdemo.pojo.User;
import com.hip.langchain4jdemo.service.UserService;
import com.hip.langchain4jdemo.utils.JwtUtil;
import com.hip.langchain4jdemo.utils.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@Tag(name = "用户管理", description = "用户管理相关接口")
public class UserController {

    @Autowired
    private UserService userService;

    @Value("${hip.jwt.admin-secret-key}")
    private String secretKey;
    @Value("${hip.jwt.admin-ttl}")
    private long adminTtl;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<String> userLogin(@RequestBody User user) {
        User dbUser = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername())
                .eq(User::getPassword, DigestUtils.md5DigestAsHex(user.getPassword().getBytes()))
                .eq(User::getIsActive, 1));

        if (dbUser == null) {
            return Result.error("用户名或密码错误");
        }

        String mac = dbUser.getEquipmentMac();
        if (mac == null || mac.trim().isEmpty()) {
            return Result.error("该用户未绑定智能设备，请联系管理员绑定设备MAC地址");
        }
        // 生成 JWT Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", dbUser.getId());
        String token = JwtUtil.createJWT(secretKey, adminTtl, claims);

        String redisKey = "user:mac:" + dbUser.getId();
        redisTemplate.opsForValue().set(redisKey, mac.trim(), Duration.ofMillis(adminTtl));

        BaseContext.setCurrentId(Long.valueOf(dbUser.getId()));

        return Result.ok(token);
    }

    /**
     * 用户注册
     */
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result<String> register(@RequestBody User user) {
        boolean exists = userService.exists(new LambdaQueryWrapper<User>()
                .and(wrapper -> wrapper
                        .eq(User::getUsername, user.getUsername())
                        .or()
                        .eq(User::getPhone, user.getPhone())));
        if (exists) {
            return Result.error("用户名或手机号已存在");
        }
        user.setPassword(DigestUtils.md5DigestAsHex(user.getPassword().getBytes()));
        user.setIsActive(1);
        userService.save(user);
        return Result.ok("注册成功");
    }

    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息")
    @GetMapping
    public Result<User> getCurrentUserInfo() {
        Long currentId = BaseContext.getCurrentId();
        User user = userService.getById(currentId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.ok(user);
    }

    /**
     * 分页查询所有用户
     */
    @Operation(summary = "分页查询用户列表")
    @GetMapping("/page")
    public Result<Page<User>> getUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone) {

        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        if (username != null && !username.isEmpty()) {
            queryWrapper.like(User::getUsername, username);
        }
        if (phone != null && !phone.isEmpty()) {
            queryWrapper.eq(User::getPhone, phone);
        }
        queryWrapper.orderByDesc(User::getId);
        userService.page(page, queryWrapper);

        // 脱敏
        page.getRecords().forEach(u -> u.setPassword(null));
        return Result.ok(page);
    }

    /**
     * 新增用户
     */
    @Operation(summary = "新增用户")
    @PostMapping
    public Result<String> addUser(@RequestBody User user) {
        userService.save(user);
        return Result.ok("新增成功");
    }

    /**
     * 修改任意用户
     */
    @Operation(summary = "修改用户")
    @PutMapping
    public Result<String> updateUser(@RequestBody User user) {
        if (user.getId() == null) {
            return Result.error("用户ID不能为空");
        }
        user.setUpdatedAt(new java.util.Date());
        boolean updated = userService.updateById(user);
        return updated ? Result.ok("修改成功") : Result.error("修改失败");
    }

    /**
     * 删除
     */
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Integer id) {
        boolean removed = userService.removeById(id);
        return removed ? Result.ok("删除成功") : Result.error("删除失败");
    }

    /**
     * 根据 ID 获取单个用户
     */
    @Operation(summary = "根据ID获取用户")
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Integer id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null); // 脱敏
        return Result.ok(user);
    }
}
