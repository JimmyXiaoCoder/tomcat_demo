# Old Web Demo

这是一个最小可运行的老式 Java Web demo：

- `demo-api`：共享 DTO 和 service interface
- `demo-ws`：传统 Tomcat WAR + `web.xml` + Spring XML + CXF，提供 REST/SOAP
- `demo-portlet`：传统 Tomcat WAR + `web.xml` + Spring XML + JSF/PrimeFaces，调用 `demo-ws`

## 项目结构

```text
demo-api/
demo-ws/
demo-portlet/
config/
```

## 外部配置

默认读取：

- `file:/etc/demo/demo-ws.properties`
- `file:/etc/demo/demo-portlet.properties`

也提供了示例文件：

- `config/demo-ws.properties.example`
- `config/demo-portlet.properties.example`

## 请求链路

1. 浏览器打开 `demo-portlet/index.xhtml`
2. JSF 页面点击“查询资产”
3. `AssetQueryBean` 进入 Spring backing bean
4. backing bean 调用 Spring 注入的 CXF JAX-RS client
5. client 请求 `demo-ws` 的 `/api/rest/assets`
6. `demo-ws` 返回资产列表到页面

`demo-ws` 里还额外放了一个 SOAP 链路：

1. `/api/soap/LayoutService`
2. Service 实现调用下游 SOAP client `layoutServiceClient`
3. 下游 client 指向同一个 demo 里的内部 SOAP endpoint

## 部署和 context path

Tomcat 里 WAR 名称通常决定 context path：

- `demo-ws.war` -> `/demo-ws`
- `demo-portlet.war` -> `/demo-portlet`

如果想要根路径，通常把 WAR 改名为 `ROOT.war`。

所以示例配置里的地址默认是：

- `http://localhost:8080/demo-ws/api/rest`
- `http://localhost:8080/demo-ws/api/soap/LayoutService`

## 本地验证

1. 安装 JDK 和 Maven
2. 可选：创建外部配置目录
   ```bash
   mkdir -p /etc/demo
   cp config/demo-ws.properties.example /etc/demo/demo-ws.properties
   cp config/demo-portlet.properties.example /etc/demo/demo-portlet.properties
   ```
3. 打包
   ```bash
   mvn clean package
   ```
4. 将 `demo-ws/target/demo-ws.war` 和 `demo-portlet/target/demo-portlet.war` 放入本地 Tomcat 的 `webapps/`
5. 启动 Tomcat
6. 访问 `http://localhost:8080/demo-portlet/index.xhtml`

## 常见排查

- 404 on `/api/rest/assets`
  - 检查 WAR 名称和 context path
  - 检查 `CXFServlet` 是否映射到 `/api/*`
- 404 on `index.xhtml`
  - 检查 `FacesServlet` 映射 `*.xhtml`
  - 检查 `web.xml` 是否加载 Spring
- 500 with property placeholder error
  - 检查 `/etc/demo/*.properties` 是否存在
  - 或先用仓库里的默认值运行
- JSON 反序列化失败
  - 检查 CXF JAX-RS client/server 是否都注册了 Jackson provider
- SOAP client 连接失败
  - 检查 `demo.downstream.layout-service-url`
  - 检查同一个 Tomcat 中 `demo-ws` 是否已启动
