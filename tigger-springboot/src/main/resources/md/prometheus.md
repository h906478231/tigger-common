# docker安装prometheus
1. 拉取镜像
docker pull bitnami/prometheus
2. 启动镜像
```shell
docker run -d --name prometheus --restart=always -p 9090:9090 -v /data/prometheus/prometheus.yml:/etc/prometheus/prometheus.yml 323da408bf48
```
3. 修改prometheus.yml
```yaml
# my global config
global:
  scrape_interval: 15s # Set the scrape interval to every 15 seconds. Default is every 1 minute.
  evaluation_interval: 15s # Evaluate rules every 15 seconds. The default is every 1 minute.
  # scrape_timeout is set to the global default (10s).

# Alertmanager configuration
alerting:
  alertmanagers:
    - static_configs:
        - targets:
          # - alertmanager:9093

# Load rules once and periodically evaluate them according to the global 'evaluation_interval'.
rule_files:
  # - "first_rules.yml"
  # - "second_rules.yml"

# A scrape configuration containing exactly one endpoint to scrape:
# Here it's Prometheus itself.
scrape_configs:
  # The job name is added as a label `job=<job_name>` to any timeseries scraped from this config.
  - job_name: "prometheus"

    # metrics_path defaults to '/metrics'
    # scheme defaults to 'http'.

    static_configs:
      - targets: ["localhost:9090"]
```
# 安装grafana
1. 拉取镜像 docker pull grafana/grafana
2. 修改文件权限读写 chmod 777 -R /data/grafana
3. 启动镜像
```shell
docker run -d --name grafana --restart=always -p 3000:3000 -v /data/grafana:/var/lib/grafana d09b57894d6e
```
4. 设置prometheus数据源, 地址填docker内网ip+port (docker inspect ) => Networks => IPAddress

# 安装mysql监控
1. 拉取镜像 docker pull bitnami/mysqld-exporter
2. 启动镜像
```shell
docker run -d --name mysqldExporter --restart=always -p 9104:9104 -v /data/mysqldExporter/.my.cnf:/root/.my.cnf -e DATA_SOURCE_NAME="root:hs19981211@(43.139.45.205:3306)/" f4cfa6cbeccc
```
# 安装系统监控
1. 拉取镜像 docker pull node_exporter
