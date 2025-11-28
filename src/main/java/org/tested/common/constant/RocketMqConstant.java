package org.tested.common.constant;

import lombok.Getter;

/**
 * RocketMQ 常量配置
 *
 */
public class RocketMqConstant {

    // 默认主题
    public static final String DEFAULT_USER_TOPIC = "user_event_topic";
    // 默认消费者组
    public static final String DEFAULT_USER_CONSUMER_GROUP = "userEventConsumerGroup";
    // 延迟级别最大值
    public static final int MAX_DELAY_LEVEL = 18;
    // 延迟级别最小值
    public static final int MIN_DELAY_LEVEL = 1;
    // 延迟级别Header键
    public static final String DELAY_LEVEL_HEADER = "DELAY";
    // 日志标识
    public static final String MQ_LOG_MARK = "[RocketMQ]";

    /**
     * 延迟级别枚举（对应RocketMQ官方定义）
     */
    @Getter
    public enum DelayLevelEnum {
        DELAY_1S(1, "1秒"),
        DELAY_5S(2, "5秒"),
        DELAY_10S(3, "10秒"),
        DELAY_30S(4, "30秒"),
        DELAY_1M(5, "1分钟"),
        DELAY_2M(6, "2分钟"),
        DELAY_3M(7, "3分钟"),
        DELAY_4M(8, "4分钟"),
        DELAY_5M(9, "5分钟"),
        DELAY_6M(10, "6分钟"),
        DELAY_7M(11, "7分钟"),
        DELAY_8M(12, "8分钟"),
        DELAY_9M(13, "9分钟"),
        DELAY_10M(14, "10分钟"),
        DELAY_20M(15, "20分钟"),
        DELAY_30M(16, "30分钟"),
        DELAY_1H(17, "1小时"),
        DELAY_2H(18, "2小时");

        // getter
        private final int level;
        private final String desc;

        DelayLevelEnum(int level, String desc) {
            this.level = level;
            this.desc = desc;
        }

        // 根据级别获取枚举
        public static DelayLevelEnum getByLevel(int level) {
            for (DelayLevelEnum enumItem : values()) {
                if (enumItem.getLevel() == level) {
                    return enumItem;
                }
            }
            throw new IllegalArgumentException(MQ_LOG_MARK + "无效的延迟级别：" + level);
        }

    }
}