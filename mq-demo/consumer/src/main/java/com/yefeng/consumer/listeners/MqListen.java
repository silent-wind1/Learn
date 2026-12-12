package com.yefeng.consumer.listeners;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class MqListen {
    // 利用RabbitListener来声明要监听的队列信息
    // 将来一旦监听的队列中有了消息，就会推送给当前服务，调用当前方法，处理消息。
    // 可以看到方法体中接收的就是消息体的内容
    @RabbitListener(queues = "simple.queue")
    public void listenSimpleQueueMessage(String msg) throws InterruptedException {
        log.info("接收到 simple.queue的消息：{}", msg);
    }

    @RabbitListener(queues = "work.queue")
    public void listenWorkQueue1(String msg) throws InterruptedException {
        log.info("消费者1接收到消息 = {}, 时间 = {}", msg, LocalTime.now());
        Thread.sleep(20);
    }


    @RabbitListener(queues = "work.queue")
    public void listenWorkQueue2(String msg) throws InterruptedException {
        log.info("消费者2接收到消息 = {}, 时间 = {}", msg, LocalTime.now());
        Thread.sleep(200);
    }

    // Fanout交换机类似于广播
//    @RabbitListener(queues = "fanout.queue2")
//    public void listenFanoutQueueMessage2(String msg) {
//        log.info("yefeng.queue1:{}", msg);
//    }
//
//    @RabbitListener(queues = "fanout.queue1")
//    public void listenFanoutQueueMessage1(String msg) {
//        log.info("yefeng.queue2:{}", msg);
//    }

//    @RabbitListener(queues = "direct.queue1")
//    public void listenDirectQueue1(String msg) {
//        log.info("消费者1接收到direct.queue1的消息 messages = {}", msg);
//    }
//
//    @RabbitListener(queues = "direct.queue2")
//    public void listenDirectQueue2(String msg) {
//        log.info("消费者1接收到direct.queue2的消息 messages = {}", msg);
//    }
//
//    @RabbitListener(queues = "topic.queue1")
//    public void listenTopicQueue1(String msg) {
//        log.info("消费者1接收到topic.queue1的消息 messages = {}", msg);
//    }
//
//    @RabbitListener(queues = "topic.queue2")
//    public void listenTopicQueue2(String msg) {
//        log.info("消费者2接收到topic.queue2的消息 messages = {}", msg);
//    }


    /**
     * Fanout交换机类似于广播
     * @param msg
     */
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "yesterday", durable = "true"),
            exchange = @Exchange(name = "yefeng.fanout", type = ExchangeTypes.FANOUT)
    ))
    public void listeningMessageByFanout(String msg) {
        System.out.println(msg);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "direct.queue"),
            exchange = @Exchange(name = "yefeng.direct")
    ))
    public void listeningMessageAnnotated(String msg) {
        log.info("接收到消息：{}", msg);
    }


    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "2026year"),
            exchange = @Exchange(name = "yefeng.direct"),
            key = "2026"
    ))
    public void listeningMessageRed(String msg) {
        log.info("2026 接收到消息：{}", msg);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "2025year"),
            exchange = @Exchange(name = "yefeng.direct"),
            key = "2025"
    ))
    public void listeningMessageBlue(String msg) {
        log.info("2025 接收到消息：{}", msg);
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "object.queue"),
            exchange = @Exchange(name = "yefeng.object", type = ExchangeTypes.TOPIC), key = "#.yefeng")
    )
    public void listeningMessageByPrintout(Map<String, Object> msg) {
        log.info("map key food = {}", msg.get("food").toString());
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "direct.queue"),
            exchange = @Exchange(name = "object.direct")
    ))
    public void listenLazyQueue(String msg) {
        log.info("接收到 lazy.queue的消息：{}", msg);
    }


    /**
     * 字符串拆分成数组，例如”ab&&2”通过”&&”做分隔符，分割得到字符串数组[“ab”,”2”]
     * 实现字符串组合，例如[“ab”,”2”]通过”&&”分隔符，组合成字符串”ab&&2”
     */
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "mom", durable = "true"),
            exchange = @Exchange(name = "yefeng.headers", type = ExchangeTypes.HEADERS)
    ))
    public void listeningMessageByHeaders(String msg) {
        String delimiter = "&&";
        List<String> result = new ArrayList<>();
        int startIndex = 0;
        int endIndex = msg.indexOf(delimiter);

        while (endIndex != -1) {
            result.add(msg.substring(startIndex, endIndex));
            startIndex = endIndex + delimiter.length();
            endIndex = msg.indexOf(delimiter, startIndex);
        }

        result.add(msg.substring(startIndex)); // 添加最后一个部分

        System.out.println(Arrays.toString(result.toArray(new String[0])));
    }



    // 只消费死信队列，缓冲队列 delay.queue 不设置监听器。
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "dead.queue", durable = "true"),
            exchange = @Exchange(name = "dead.direct"),
            key = "dead"
    ))
    public void listenDeadQueue(String msg) {
        log.info("死信队列收到消息：{}", msg);
    }

}
