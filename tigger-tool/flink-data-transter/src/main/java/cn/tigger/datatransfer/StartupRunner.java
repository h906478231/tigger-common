package cn.tigger.datatransfer;

import cn.tigger.datatransfer.core.FetchOrderToEsSink;
import cn.tigger.datatransfer.core.JSONDebeziumDeserializationSchema;
import com.ververica.cdc.connectors.mysql.MySqlSource;
import com.ververica.cdc.connectors.mysql.table.StartupOptions;
import com.ververica.cdc.debezium.DebeziumSourceFunction;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.apache.flink.streaming.connectors.elasticsearch7.ElasticsearchSink;
import org.apache.flink.table.api.EnvironmentSettings;
import org.apache.flink.table.api.SqlDialect;
import org.apache.flink.table.api.TableResult;
import org.apache.flink.table.api.bridge.java.StreamTableEnvironment;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * @author : limeizi
 * @date : 2023/2/28 9:53
 */
@Slf4j
@Component
public class StartupRunner implements ApplicationRunner {

    /**
     * 连接超时时间
     */
    private int connectTimeout = 5000;

    /**
     * Socket 连接超时时间
     */
    private int socketTimeout = 10000;

    /**
     * 获取连接的超时时间
     */
    private int connectionRequestTimeout = 5000;

    /**
     * 最大连接数
     */
    private int maxConnectNum = 100;

    /**
     * 最大路由连接数
     */
    private int maxConnectPerRoute = 100;

    /**
     *  es 客户端keep alive 时间
     */
    private final static int MAX_CLIENT_KEEP_ALIVE_SECONDS = 60 * 1000;

    private final FetchOrderToEsSink fetchOrderToEsSink;

    public StartupRunner(FetchOrderToEsSink fetchOrderToEsSink) {
        this.fetchOrderToEsSink = fetchOrderToEsSink;
    }


    @Override
    public void run(ApplicationArguments args) throws Exception {
        new Thread(() -> {
            try {
                flinkCdc();
            } catch (Exception e) {
                log.info("cdc error : {}", ExceptionUtils.getStackTrace(e));
            }
        }).start();
//        flinkSqlCdc();
    }

    private void flinkCdc() throws Exception {
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

//        DebeziumSourceFunction<String> source = MySqlSource.<String>builder()
//                .hostname("42.193.146.70")
//                .port(3306)
//                .username("root")
//                .password("XMLLYsupersecret!!")
//                .databaseList("hs-test") //数据库用逗号分隔
//                .tableList("hs-test.wechat_contact")//库.表 逗号分隔
//                .deserializer(
//                        new JSONDebeziumDeserializationSchema()) // converts SourceRecord to JSON String
//                .startupOptions(StartupOptions.latest())
//                .build();

        // ai配置系统开发
        DebeziumSourceFunction<String> source = MySqlSource.<String>builder()
                .hostname("42.193.146.70")
                .port(7777)
                .username("root")
                .password("XMLLYsupersecret!!")
                .databaseList("ticket_system_jitu") //数据库用逗号分隔
                .tableList("ticket_system_jitu.ts_order_2.*")//库.表 逗号分隔
                .deserializer(
                        new JSONDebeziumDeserializationSchema()) // converts SourceRecord to JSON String
                .startupOptions(StartupOptions.latest())
                .build();

        // 工单测试环境
//        DebeziumSourceFunction<String> source = MySqlSource.<String>builder()
//                .hostname("192.168.8.93")
//                .port(31461)
//                .username("root")
//                .password("wecomwecom")
//                .databaseList("ticketsystem-new") //数据库用逗号分隔
//                .tableList("ticketsystem-new.ts_order_2.*")//库.表 逗号分隔
//                .deserializer(
//                        new JSONDebeziumDeserializationSchema()) // converts SourceRecord to JSON String
//                .startupOptions(StartupOptions.latest())
//                .build();


//        Properties properties = new Properties();
//        properties.setProperty("snapshot.locking.mode","none");
//        properties.setProperty("snapshot.mode","never");
//        DebeziumSourceFunction<String> source = MySqlSource.<String>builder()
//                .hostname("gz-cdb-ks9v6lv1.sql.tencentcdb.com")
//                .port(63553)
//                .username("dev")
//                .password("93o@rlQY3")
//                .databaseList("aisystem") //数据库用逗号分隔
//                .tableList("aisystem.order_create_record_express_num_mapping")//库.表 逗号分隔
//                .deserializer(
//                        new JSONDebeziumDeserializationSchema()) // converts SourceRecord to JSON String
//                .startupOptions(StartupOptions.latest())
//                .debeziumProperties(properties)
//                .build();


        ElasticsearchSink.Builder<String> esB = new ElasticsearchSink.Builder<String>(
                Collections.singletonList(new HttpHost("192.168.8.93", 30444, "http")), fetchOrderToEsSink);

        esB.setBulkFlushMaxActions(1);
        esB.setFailureHandler(new EsActionRequestFailureHandler());
        //设置用户名密码
        esB.setRestClientFactory(
                restClientBuilder -> {
                    // 加了会序列化失败
//                    // 异步连接延时配置
//                    restClientBuilder.setRequestConfigCallback(requestConfigBuilder -> {
//                        requestConfigBuilder.setConnectTimeout(connectTimeout);
//                        requestConfigBuilder.setSocketTimeout(socketTimeout);
//                        requestConfigBuilder.setConnectionRequestTimeout(connectionRequestTimeout);
//                        return requestConfigBuilder;
//                    });

                    restClientBuilder.setHttpClientConfigCallback(httpAsyncClientBuilder -> {
                        httpAsyncClientBuilder.setKeepAliveStrategy((response, context) -> MAX_CLIENT_KEEP_ALIVE_SECONDS);
                        CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
                        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials("elastic", "lianluoyi"));
                        return httpAsyncClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
                    });
                }
        );

        env
                .addSource(source)
                .setParallelism(1)
//                .addSink(new MyEsSink())
                .addSink(esB.build());

        env.executeAsync("localCDC");
        log.info("flinkCdc doing !!!");
//        env.execute("localCDC");
    }


    public void flinkSqlCdc() throws Exception {

        String url = "jdbc:mysql://42.193.146.70:3306/hs-test";
        String userName = "root";
        String password = "XMLLYsupersecret!!";
        String mysqlSinkTable = "test_cdc_sink";

        EnvironmentSettings fsSettings = EnvironmentSettings.newInstance()
                .useBlinkPlanner()
                .inStreamingMode()
                .build();
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        env.setParallelism(1);
        StreamTableEnvironment tableEnv = StreamTableEnvironment.create(env, fsSettings);


        tableEnv.getConfig().setSqlDialect(SqlDialect.DEFAULT);


        // 数据源表
        String sourceDDL =
                "CREATE TABLE mysql_binlog (  id INT NOT NULL,  name STRING,  description STRING,  weight DECIMAL(10,3),  PRIMARY KEY(id) NOT ENFORCED) WITH (  'connector' = 'mysql-cdc',  'hostname' = '42.193.146.70',  'port' = '3306',  'username' = 'root',  'password' = 'XMLLYsupersecret!!',  'database-name' = 'hs-test',  'table-name' = 'hs-test.');";
        String sourceDDL2 = "CREATE TABLE orders (\n" +
                "  order_id INT,\n" +
                "  order_date TIMESTAMP(0),\n" +
                "  customer_name STRING,\n" +
                "  price DECIMAL(10, 5),\n" +
                "  product_id INT,\n" +
                "  order_status BOOLEAN\n" +
                ") WITH (\n" +
                "  'connector' = 'mysql-cdc',\n" +
                "  'hostname' = '42.193.146.70',\n" +
                "  'port' = '3306',\n" +
                "  'username' = 'root',\n" +
                "  'password' = 'XMLLYsupersecret!!',\n" +
                "  'database-name' = 'hs-test',\n" +
                "  'table-name' = 'orders'\n" +
                ");\n";


        // 输出目标表
        String sinkDDL =
                "CREATE TABLE test_cdc_sink (\n" +
                        " id INT NOT NULL,\n" +
                        " name STRING,\n" +
                        " description STRING,\n" +
                        " PRIMARY KEY (id) NOT ENFORCED \n " +
                        ") WITH (\n" +
                        " 'connector' = 'jdbc',\n" +
                        " 'driver' = 'com.mysql.cj.jdbc.Driver',\n" +
                        " 'url' = '" + url + "',\n" +
                        " 'username' = '" + userName + "',\n" +
                        " 'password' = '" + password + "',\n" +
                        " 'table-name' = '" + mysqlSinkTable + "'\n" +
                        ")";
        // 简单的聚合处理
        String transformSQL =
                "insert into wechat_user_copy1 select * from wechat_user";

        tableEnv.executeSql(sourceDDL);
        tableEnv.executeSql(sinkDDL);
        TableResult result = tableEnv.executeSql(transformSQL);

        // 等待flink-cdc完成快照
        result.print();
        env.execute("sync-flink-cdc");
    }

}
