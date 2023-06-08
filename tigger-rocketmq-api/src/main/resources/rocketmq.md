# docker启动
(docker安装文章) {https://blog.csdn.net/ming19951224/article/details/109063041}
```shell
## 启动namesrv
docker run -d --restart=always --name rocketmq-server -p9876:9876 -v /home/data/rocketmq/namesrv/logs:/root/logs -v /home/data/rocketmq/namesrv/store:/root/store -e "MAX POSSIBLE HEAP=134217728" 2cee sh mqnamesrv
## 启动broker
docker run -d --restart=always --name rocketmq-broker --link rocketmq-server:namesrv -p 10911:10911 -p 10909:10909 -v  /home/data/rocketmq/broker/logs:/root/logs -v  /home/data/rocketmq/data/broker/store:/root/store -v /home/data/rocketmq/conf/broker.conf:/home/rocketmq/rocketmq-4.9.2/conf/broker.conf -e "NAMESRV_ADDR=namesrv:9876" -e "MAX_POSSIBLE_HEAP=134217728" 2cee sh mqbroker -c /home/rocketmq/rocketmq-4.9.2/conf/broker.conf
## console
docker run -d --restart=always --name rmqadmin -e "JAVA_OPTS=-Drocketmq.namesrv.addr=43.139.45.205:9876 -Dcom.rocketmq.sendMessageWithVIPChannel=false" -p 9999:8080 pangliang/rocketmq-console-ng
```

# 基本概念
model image:
![img.png](img.png)

1. consumerGroup -> 消费者组, 处于同一个消费者组下的消费者,只会有一个消费者消费生产者发送的消息,相当于amq的队列queue
   如果多个消费者对应不同的consumerGroup, 则相当于广播的形式,每个消费者都会接收到生产者生产的消息.
2. topic -> 主题, producer和consumer再同一group的基础上,且对应同一个topic,才能收发
   
3. 