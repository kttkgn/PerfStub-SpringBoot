package org.tested.common.constant;


import java.util.concurrent.TimeUnit;

/***
 */
public class RedisConstants {

    /**
     * 用户信息缓存 Key 前缀：user:info:1
     */
    public static final String USER_INFO_KEY_PREFIX = "user:info:";

    /**
     * 用户信息缓存过期时间（分钟）
     */
    public static final Long USER_INFO_EXPIRE_MINUTES = 30L;

    /**
     * 用户空值缓存过期时间（分钟，防止缓存穿透）
     */
    public static final Long USER_NULL_VALUE_EXPIRE_MINUTES = 5L;


    /**
     * 默认缓存时间单位（分钟）
     */
    public static final TimeUnit DEFAULT_TIME_UNIT = TimeUnit.MINUTES;
}