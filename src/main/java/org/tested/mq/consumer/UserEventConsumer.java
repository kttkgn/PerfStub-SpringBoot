package org.tested.mq.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Service;
import org.tested.common.constant.RocketMqConstant;
import org.tested.common.exception.RocketMqBizException;


/**
 * 用户事件消费者（Java 1.8 兼容 + 无弃用API）
 *
 * @author tested
 * @date 2025-11-27
 */
@Slf4j
@Service
@RocketMQMessageListener(
        topic = RocketMqConstant.DEFAULT_USER_TOPIC,
        consumerGroup = RocketMqConstant.DEFAULT_USER_CONSUMER_GROUP,
        consumeMode = ConsumeMode.CONCURRENTLY,
        messageModel = MessageModel.CLUSTERING,
        consumeThreadNumber = 10,
        maxReconsumeTimes = 3
)
public class UserEventConsumer implements RocketMQListener<String> {

    // 自定义判空方法（避免依赖弃用API）
    private boolean isStringBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    @Override
    public void onMessage(String message) {
        log.info("{} 【UserEventConsumer】开始消费消息，内容：{}", RocketMqConstant.MQ_LOG_MARK, message);

        try {
            // 消息校验（使用自定义判空方法）
            if (isStringBlank(message)) {
                log.warn("{} 【UserEventConsumer】收到空消息，忽略消费", RocketMqConstant.MQ_LOG_MARK);
                return;
            }

            // 业务处理
            handleUserEvent(message);

            log.info("{} 【UserEventConsumer】消息消费成功，内容：{}", RocketMqConstant.MQ_LOG_MARK, message);

        } catch (RocketMqBizException e) {
            log.error("{} 【UserEventConsumer】消息消费业务异常，错误码：{}，消息：{}",
                    RocketMqConstant.MQ_LOG_MARK, e.getErrorCode(), message, e);
            throw e;
        } catch (Exception e) {
            log.error("{} 【UserEventConsumer】消息消费系统异常，消息：{}",
                    RocketMqConstant.MQ_LOG_MARK, message, e);
            throw new RocketMqBizException("MQ-500", "用户事件消费失败：" + e.getMessage(), e);
        }
    }

    /**
     * 处理用户事件
     */
    private void handleUserEvent(String message) {
        try {
            // 模拟业务异常
            if (!isStringBlank(message) && message.contains("error")) {
                throw new RocketMqBizException("MQ-400", "消息内容包含非法关键词：error");
            }
            log.debug("{} 【UserEventConsumer】处理用户事件，消息内容：{}", RocketMqConstant.MQ_LOG_MARK, message);
        } catch (Exception e) {
            throw new RocketMqBizException("MQ-500", "处理用户事件失败：" + e.getMessage(), e);
        }
    }
}