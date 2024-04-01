package cn.tigger.datatransfer;

import cn.tigger.datatransfer.config.CheckpointProperties;
import cn.tigger.datatransfer.config.DataSourceProperties;
import cn.tigger.datatransfer.core.FetchOrderToEsSink;
import cn.tigger.datatransfer.core.JSONDebeziumDeserializationSchema;
import cn.tigger.datatransfer.util.SavepointUtils;
import com.ververica.cdc.connectors.mysql.MySqlSource;
import com.ververica.cdc.connectors.mysql.table.StartupOptions;
import com.ververica.cdc.debezium.DebeziumSourceFunction;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.flink.api.common.JobExecutionResult;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.typeinfo.TypeInformation;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.connector.file.src.FileSource;
import org.apache.flink.connector.file.src.reader.FileRecordFormat;
import org.apache.flink.core.execution.JobClient;
import org.apache.flink.core.execution.JobListener;
import org.apache.flink.core.fs.Path;
import org.apache.flink.runtime.jobgraph.SavepointRestoreSettings;
import org.apache.flink.streaming.api.CheckpointingMode;
import org.apache.flink.streaming.api.TimeCharacteristic;
import org.apache.flink.streaming.api.datastream.DataStreamSink;
import org.apache.flink.streaming.api.environment.CheckpointConfig;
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

import javax.annotation.Nullable;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author : limeizi
 * @date : 2023/2/28 9:53
 */
@Slf4j
@Component
public class StartupRunner implements ApplicationRunner {

    public static final AtomicInteger Numbers = new AtomicInteger();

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
    private final CheckpointProperties checkPointProperties;
    private final DataSourceProperties dataSourceProperties;

    public StartupRunner(FetchOrderToEsSink fetchOrderToEsSink, CheckpointProperties checkPointProperties, DataSourceProperties dataSourceProperties) {
        this.fetchOrderToEsSink = fetchOrderToEsSink;
        this.checkPointProperties = checkPointProperties;
        this.dataSourceProperties = dataSourceProperties;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        new Thread(() -> {
            try {
                flinkCdc();
                fileCDC();
            } catch (Exception e) {
                log.info("cdc error : {}", ExceptionUtils.getStackTrace(e));
            }
        }).start();
//        flinkSqlCdc();
    }

    private void fileCDC() {

    }

    private void flinkCdc() throws Exception {

        // 故障恢复设置
        // 获取配置的恢复点路径, 首次运行不存在会默认进行创建
        String saveDir = checkPointProperties.getSaveDir();
        File folder = new File(saveDir);
        if (!folder.exists() && !folder.isDirectory()) {
            if (!folder.mkdirs()) {
                throw new IllegalStateException("文件夹创建失败");
            }
        }
        String dataSourceType = dataSourceProperties.getType().name().toLowerCase();
        String dataSourceSaveDir = saveDir + File.separator + dataSourceType;
        String savepointDir = SavepointUtils.getSavepointRestore(dataSourceSaveDir);
        Configuration configuration = new Configuration();
        if (savepointDir != null) {
            // 设置恢复点路径
            log.info("设置恢复点路径: {}", savepointDir);
            SavepointRestoreSettings savepointRestoreSettings = SavepointRestoreSettings.forPath(savepointDir);
            SavepointRestoreSettings.toConfiguration(savepointRestoreSettings, configuration);
        }

        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment(configuration);

        // // 设置事件时间和水印生成器
        env.setStreamTimeCharacteristic(TimeCharacteristic.EventTime);

        // 启用检查点并设置检查点的保存路径
        env.enableCheckpointing(checkPointProperties.getInterval(), CheckpointingMode.EXACTLY_ONCE);
        CheckpointConfig checkpointConfig = env.getCheckpointConfig();
        checkpointConfig.setCheckpointStorage(checkPointProperties.getStorageType().getPrefix() + dataSourceSaveDir);

        DebeziumSourceFunction<String> source = MySqlSource.<String>builder()
                .hostname("42.193.146.70")
                .port(3306)
                .username("root")
                .password("XMLLYsupersecret!!")
                .databaseList("tigger") //数据库用逗号分隔
                .tableList("tigger.ts_order_2307_1")//库.表 逗号分隔
                .deserializer(
                        new JSONDebeziumDeserializationSchema()) // converts SourceRecord to JSON String
                .startupOptions(StartupOptions.latest())
//                .startupOptions(StartupOptions.timestamp(1710966776000L))
                .build();

        // ai配置系统开发
//        DebeziumSourceFunction<String> source = MySqlSource.<String>builder()
//                .hostname("42.193.146.70")
//                .port(7777)
//                .username("root")
//                .password("XMLLYsupersecret!!")
//                .databaseList("ticket_system_jitu") //数据库用逗号分隔
//                .tableList("ticket_system_jitu.ts_order_2.*")//库.表 逗号分隔
//                .deserializer(
//                        new JSONDebeziumDeserializationSchema()) // converts SourceRecord to JSON String
//                .startupOptions(StartupOptions.latest())
//                .build();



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




        env.registerJobListener(new JobListener() {
            @Override
            public void onJobSubmitted(@Nullable JobClient jobClient, @Nullable Throwable throwable) {
                System.out.println("onJobSubmitted = " + jobClient.toString());
            }

            @Override
            public void onJobExecuted(@Nullable JobExecutionResult jobExecutionResult, @Nullable Throwable throwable) {
                System.out.println("onJobExecuted = " + jobExecutionResult.toString());
            }
        });

        JobClient Jobclient = env.executeAsync("localCDC");

        log.info("flinkCdc doing !!!");
//        env.execute("localCDC");
    }


    public void flinkSqlCdc() throws Exception {
//        DebeziumSourceFunction<String> mySqlSource = MySqlSource.<String>builder()
//                .hostname("42.193.146.70")
//                .port(7777)
//                .username("root")
//                .password("XMLLYsupersecret!!")
//                .databaseList("ticket_system_jitu") //数据库用逗号分隔
//                .tableList("ticket_system_jitu.ts_order_2.*")//库.表 逗号分隔
//                .deserializer(
//                        new JSONDebeziumDeserializationSchema()) // converts SourceRecord to JSON String
//                .build();
//
//        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
//
//        // enable checkpoint
//        env.enableCheckpointing(3000);
//
//        env
//                .fromSource(mySqlSource, WatermarkStrategy.noWatermarks(), "MySQL Source")
//                // set 4 parallel source tasks
//                .setParallelism(4)
//                .print().setParallelism(1); // use parallelism 1 for sink to keep message ordering
//
//        env.execute("Print MySQL Snapshot + Binlog");
    }

}
