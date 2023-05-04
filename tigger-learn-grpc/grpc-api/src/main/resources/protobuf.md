## 协议: http2.0 (#二进制 #全双工)

```markdown
1. http1.x协议 1.0: 请求响应的模式 `短链接,无状态,单工`, http是应用层协议,基于TCP的长连接,只不过主动断开,而成为短链接, 如果要推送,需要客户但轮询的方式拉取 1.1:
   请求响应的模式 `有限的长连接-keepLive` 衍生websocket 共性: 1.传输文本数据 2.本质上是无法双工通信 3.三次请求 拿HTML拿JS拿CSS
2. HTTP2 1)二进制协议,可读性差 2)双工通信 3)**多路复用**(一个连接可以请求多个数据)
3. HTTP2的三个概念实现**多路复用**
   1)数据流 stream 2)消息 message 3)帧 frame
4. 其他相关概念 1.流的优先级(权重), 可以修改流的权重来控制传输顺序 2.流控 客户端发送太快了,通知client暂停数据的发送 (TCP的滑动窗口)
```

`数据流图`:

![image-20230429155714124](../../../../../tigger-springboot/src/main/resources/resource/image-20230429155714124.png)

## 序列化: protobuf (IDL语言)

`特点`: 与语言和平台无关

`两个版本`: protobuf2和3, 3是主流

`编译器`: 将protobuf转化为特定语言 => [编译器安装地址](https://github.com/protocolbuffers/protobuf/releases?page=2)

1. 直接解压到目录

2. 直接配置环境变量

   ```markdown
   1. 查看版本
   	protoc --version
   ```

`idea开发插件`: Protobuf

- 与java相关的语法

  ```markdown
  # option java_multiple_files = false; 生成一个源文件还是多个源文件
  # option java_package = "com.suns"; 指定protobuf生成的类 放置在哪个包中
  # java_outer_classname = "XXXX"; 设置所有protobuf生成的java类的外层类
  ```

- 逻辑包(java不需要)

  ```markdown
  
  ```

- 数据类型

- 枚举
  ```protobuf 
  enum XXX{
    spring = 0;
    summer = 1;
  }
  // 枚举必须从0开始
  ```
- 消息 message
    ```protobuf
    messsage LoginRequest {
        string username =1;
        string password = 2;
        int32 age = 3;  
    }
    // 编号从 1 -> 2^29-1 注意: 19000 -19999 不能用
        
    ```
- 服务 service
    ```protobuf
    service HelloService{
      rpc hello (HelloRequest) returns(HelloResponse){}
    } 
    ``` 

## 实战开发步骤

1. 编写.proto的idl语言文件
2. 将proto文件转化为java代码(使用Maven插件)[插件github地址](https://github.com/grpc/grpc-java)

    ```xml
       <!--grpc-->
        <dependency>
            <groupId>io.grpc</groupId>
            <artifactId>grpc-netty-shaded</artifactId>
            <version>1.54.1</version>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>io.grpc</groupId>
            <artifactId>grpc-protobuf</artifactId>
            <version>1.54.1</version>
        </dependency>
        <dependency>
            <groupId>io.grpc</groupId>
            <artifactId>grpc-stub</artifactId>
            <version>1.54.1</version>
        </dependency>
        <dependency> <!-- necessary for Java 9+ -->
            <groupId>org.apache.tomcat</groupId>
            <artifactId>annotations-api</artifactId>
            <version>6.0.53</version>
            <scope>provided</scope>
        </dependency>  
        <build>
            <extensions>
              <extension>
                <groupId>kr.motd.maven</groupId>
                <artifactId>os-maven-plugin</artifactId>
                <version>1.7.1</version>
              </extension>
            </extensions>
            <plugins>
              <plugin>
                <groupId>org.xolstice.maven.plugins</groupId>
                <artifactId>protobuf-maven-plugin</artifactId>
                <version>0.6.1</version>
                <configuration>
                  <protocArtifact>com.google.protobuf:protoc:3.21.7:exe:${os.detected.classifier}</protocArtifact>
                  <pluginId>grpc-java</pluginId>
                  <pluginArtifact>io.grpc:protoc-gen-grpc-java:1.54.1:exe:${os.detected.classifier}</pluginArtifact>
                </configuration>
                <executions>
                  <execution>
                    <goals>
                      <goal>compile</goal>
                      <goal>compile-custom</goal>
                    </goals>
                  </execution>
                </executions>
              </plugin>
            </plugins>
        </build>
    ```

## 代码开发

1. 编写服务端实现类
   ```java
   
   ```     
2. 编写服务端启动服务
   ```java
   public static void main(String[] args){
        ServerBuilder serverBuilder = ServerBuilder.forPort(9999);
        // 添加服务实现类
        serverBuilder.addService(new HelloServucecImpl());
        Server server = serverBuilder.build();
        server.start();
        server.awaitTermination();
   }
   ```
2. 编写客户端启动服务

## 四种RPC的通信方式

1. 简单RPC (一个请求一个响应)

```markdown
    1. 客户端向服务端发送消息, 并阻塞等待响应
    2. 服务端处理完成,响应客户端
```

2. 服务端流式RPC(服务端不同时刻返回多个结果)

```markdown
    1.客户端请求服务端
    2.服务端返回数据1,客户端接收数据1
    3.服务端返回数据2,客户端接收数据2
    语法:
    在service的响应体前加上 stream 关键字
    rpc hello(request) returns (stream response){}
```