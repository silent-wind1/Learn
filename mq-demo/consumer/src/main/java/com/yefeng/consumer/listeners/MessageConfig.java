package com.yefeng.consumer.listeners;



import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;


@Component
public class MessageConfig {

    @Bean
    public MessageConverter messageConverter() {
        // 1.定义消息转换器
        Jackson2JsonMessageConverter jackson2JsonMessageConverter = new Jackson2JsonMessageConverter();
        // 2.配置自动创建消息id，用于识别不同消息，也可以在业务中基于ID判断是否是重复消息
        jackson2JsonMessageConverter.setCreateMessageIds(true);
        return jackson2JsonMessageConverter;
    }



    @Bean
    public Declarables deadLetterDemo() {
        DirectExchange bufferExchange = new DirectExchange("delay.direct");
        // 缓冲队列没有消费者，由 RabbitMQ 将过期消息经死信交换机转入死信队列。
        Queue bufferQueue = QueueBuilder.durable("delay.queue")
                .deadLetterExchange("dead.direct")
                .deadLetterRoutingKey("dead")
                .build();

        return new Declarables(
                bufferExchange, bufferQueue,
                BindingBuilder.bind(bufferQueue).to(bufferExchange).with("delay"));
    }
}
