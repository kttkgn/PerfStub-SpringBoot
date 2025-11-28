package org.tested.mq.producer;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.tested.common.constant.RocketMqConstant;
import org.tested.common.exception.RocketMqBizException;


/**
 * RocketMQ 通用生产者（Java 1.8 兼容 + 无弃用API）
 *
 * @author tested
 * @date 2025-11-27
 */

@Slf4j
@Component
public class RocketMqProducer {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Value("${rocketmq.topic.user:${rocketmq.constant.default.user.topic:" + RocketMqConstant.DEFAULT_USER_TOPIC + "}}")
    private String userTopic;

    // ========== 自定义工具方法（替代弃用的isEmpty，1.8兼容） ==========

    /**
     * 字符串判空（兼容Java 1.8，等效于isBlank逻辑）
     *
     * @param str 待判断字符串
     * @return true=空/全空格，false=非空
     */
    private boolean isStringBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * 拼接Topic:Tag（使用自定义判空方法，无弃用警告）
     */
    private String buildTargetTopic(String topic, String tag) {
        if (isStringBlank(tag)) {
            return topic;
        }
        return String.format("%s:%s", topic, tag);
    }

    /**
     * 基础参数校验
     */
    private void validateBaseParams(String topic, Object payload) {
        try {
            Assert.hasText(topic, RocketMqConstant.MQ_LOG_MARK + "消息主题不能为空");
            Assert.notNull(payload, RocketMqConstant.MQ_LOG_MARK + "消息体不能为空");
        } catch (IllegalArgumentException e) {
            throw new RocketMqBizException("MQ-400", e.getMessage(), e);
        }
    }

    // ========== 基础消息发送 ==========
    public void sendMessage(String topic, String tag, Object payload) {
        String targetTopic = buildTargetTopic(topic, tag);
        try {
            validateBaseParams(topic, payload);

            log.info("{} 开始发送普通消息，目标主题：{}，消息体：{}", RocketMqConstant.MQ_LOG_MARK, targetTopic, payload);
            rocketMQTemplate.convertAndSend(targetTopic, payload);
            log.info("{} 普通消息发送成功，目标主题：{}", RocketMqConstant.MQ_LOG_MARK, targetTopic);

        } catch (RocketMqBizException e) {
            throw e;
        } catch (Exception e) {
            log.error("{} 普通消息发送失败，目标主题：{}", RocketMqConstant.MQ_LOG_MARK, targetTopic, e);
            throw new RocketMqBizException("MQ-500", "消息发送失败[topic:" + targetTopic + "]：" + e.getMessage(), e);
        }
    }

    // ========== 业务封装方法 ==========
    public void sendUserMessage(String tag, Object payload) {
        sendMessage(this.userTopic, tag, payload);
    }

    // ========== 延迟消息 ==========
    public void sendDelayMessage(String topic, String tag, Object payload, int delayLevel) {
        String targetTopic = buildTargetTopic(topic, tag);
        try {
            validateBaseParams(topic, payload);
            if (delayLevel < RocketMqConstant.MIN_DELAY_LEVEL || delayLevel > RocketMqConstant.MAX_DELAY_LEVEL) {
                throw new RocketMqBizException("MQ-400",
                        RocketMqConstant.MQ_LOG_MARK + "延迟级别必须在1-18之间，当前值：" + delayLevel);
            }

            Message<Object> delayMessage = MessageBuilder.withPayload(payload)
                    .setHeader(RocketMqConstant.DELAY_LEVEL_HEADER, delayLevel)
                    .build();

            log.info("{} 开始发送延迟消息，目标主题：{}，延迟级别：{}({})，消息体：{}",
                    RocketMqConstant.MQ_LOG_MARK,
                    targetTopic,
                    delayLevel,
                    RocketMqConstant.DelayLevelEnum.getByLevel(delayLevel).getDesc(),
                    payload);
            rocketMQTemplate.convertAndSend(targetTopic, delayMessage);
            log.info("{} 延迟消息发送成功，目标主题：{}", RocketMqConstant.MQ_LOG_MARK, targetTopic);

        } catch (RocketMqBizException e) {
            throw e;
        } catch (Exception e) {
            log.error("{} 延迟消息发送失败，目标主题：{}", RocketMqConstant.MQ_LOG_MARK, targetTopic, e);
            throw new RocketMqBizException("MQ-500", "延迟消息发送失败[topic:" + targetTopic + "]：" + e.getMessage(), e);
        }
    }

    // ========== 顺序消息 ==========
    public void sendOrderlyMessage(String topic, String tag, Object payload, String hashKey) {
        String targetTopic = buildTargetTopic(topic, tag);
        try {
            validateBaseParams(topic, payload);
            if (isStringBlank(hashKey)) { // 使用自定义判空方法
                throw new RocketMqBizException("MQ-400", RocketMqConstant.MQ_LOG_MARK + "顺序消息hashKey不能为空");
            }

            log.info("{} 开始发送顺序消息，目标主题：{}，hashKey：{}，消息体：{}",
                    RocketMqConstant.MQ_LOG_MARK, targetTopic, hashKey, payload);
            rocketMQTemplate.syncSendOrderly(targetTopic, payload, hashKey);
            log.info("{} 顺序消息发送成功，目标主题：{}，hashKey：{}",
                    RocketMqConstant.MQ_LOG_MARK, targetTopic, hashKey);

        } catch (RocketMqBizException e) {
            throw e;
        } catch (Exception e) {
            log.error("{} 顺序消息发送失败，目标主题：{}，hashKey：{}",
                    RocketMqConstant.MQ_LOG_MARK, targetTopic, hashKey, e);
            throw new RocketMqBizException("MQ-500", "顺序消息发送失败[topic:" + targetTopic + "]：" + e.getMessage(), e);
        }
    }

    // ========== 自定义消息头 ==========
    public void sendMessageWithHeader(String topic, String tag, Object payload, String headerKey, String headerValue) {
        if (isStringBlank(headerKey)) { // 使用自定义判空方法
            throw new RocketMqBizException("MQ-400", "自定义消息头Key不能为空");
        }
        Message<Object> message = MessageBuilder.withPayload(payload)
                .setHeader(headerKey, headerValue)
                .build();
        sendMessage(topic, tag, message);
    }
}