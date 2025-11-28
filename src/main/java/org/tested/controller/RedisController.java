package org.tested.controller;

import org.springframework.web.bind.annotation.*;
import org.tested.common.util.RedisUtil;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/redis")
public class RedisController {

    @Resource
    private RedisUtil redisUtil;

    /**
     * 存储数据
     * 示例：/redis/set?key=user:1&value=zhangsan&timeout=30
     */
    @GetMapping("/set")
    public String set(@RequestParam String key,
                      @RequestParam String value,
                      @RequestParam(required = false, defaultValue = "30") long timeout) {
        redisUtil.set(key, value, timeout, TimeUnit.MINUTES);
        return "成功存储：key=" + key + ", value=" + value;
    }

    /**
     * 获取数据
     * 示例：/redis/get?key=user:1
     */
    @GetMapping("/get")
    public Object get(@RequestParam String key) {
        return redisUtil.get(key);
    }

    /**
     * 删除数据
     * 示例：/redis/delete?key=user:1
     */
    @GetMapping("/delete")
    public String delete(@RequestParam String key) {
        boolean success = redisUtil.delete(key);
        return success ? "删除成功" : "删除失败（key不存在）";
    }
}