# Old Web Demo

这是一个最小可运行的老式 Java Web demo：

- `demo-api`：共享 DTO 和 service interface
- `demo-ws`：传统 Tomcat WAR + `web.xml` + Spring XML + CXF，提供 REST/SOAP，并使用 Hibernate + H2 做模拟持久化
- `demo-portlet`：传统 Tomcat WAR + `web.xml` + Spring XML + JSF/PrimeFaces，调用 `demo-ws`

## 项目结构

```text
demo-api/
demo-ws/
demo-portlet/
config/
```

## 模块职责

`demo-api` 是前后端共享的契约模块。REST 接口、SOAP 接口、DTO 都放在这里，`demo-portlet` 和 `demo-ws` 都依赖它。

`demo-ws` 是后端服务模块。它通过 `CXFServlet` 暴露 `/api/*`，其中 REST 地址在 `/api/rest` 下，SOAP 地址在 `/api/soap` 下。资产查询接口的数据来自 H2 内存数据库，并通过 Hibernate 查询。

`demo-portlet` 是页面模块。页面由 JSF/PrimeFaces 渲染，按钮触发 backing bean 方法，backing bean 再调用 Spring 注入的 CXF JAX-RS client。

## 外部配置

默认读取：

- `file:/etc/demo/demo-ws.properties`
- `file:/etc/demo/demo-portlet.properties`

如果文件不存在，项目会使用 Spring XML 中的默认值。

示例文件：

- `config/demo-ws.properties.example`
- `config/demo-portlet.properties.example`

当前示例配置：

```properties
demo.ws.base-url=http://localhost:8080/demo-ws
demo.asset.prefix=AST-
demo.layout.prefix=LAYOUT-
demo.downstream.layout-service-url=http://localhost:8080/demo-ws/api/soap/downstream/LayoutService
```

## 请求链路

以资产查询为例：

1. 浏览器打开 `http://localhost:8080/demo-portlet/index.xhtml`
2. 页面点击“查询资产”
3. `index.xhtml` 调用 `#{assetQueryBean.queryAssets}`
4. `AssetQueryBean` 调用 Spring 注入的 `assetRestClient`
5. `assetRestClient` 请求 `demo-ws` 的 `GET /api/rest/assets`
6. `AssetRestResource` 调用 `AssetService`
7. `AssetService` 使用 Hibernate 从 H2 内存库查询 `AssetEntity`
8. 后端返回 JSON，页面局部刷新资产表格

完整地址默认是：

```text
GET http://localhost:8080/demo-ws/api/rest/assets
```

## 本地部署运行

### 1. 准备 JDK、Maven、Tomcat

建议使用 JDK 17 或 JDK 21。当前项目的 Maven 编译配置使用了 `maven.compiler.release=8`，如果 Maven 实际使用的是 JDK 8，会出现不识别 `--release` 的编译错误。

Windows PowerShell 示例：

```powershell
$env:JAVA_HOME="D:\Program Files\env\Java\jdk17"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
& "D:\Program Files\env\apache-maven-3.9.16\bin\mvn.cmd" -version
```

确认 Maven 输出中的 Java version 是 17 或更高。

### 2. 可选：准备外部配置

Linux/macOS：

```bash
mkdir -p /etc/demo
cp config/demo-ws.properties.example /etc/demo/demo-ws.properties
cp config/demo-portlet.properties.example /etc/demo/demo-portlet.properties
```

Windows 上如果不方便创建 `/etc/demo`，可以先跳过这一步。Spring XML 里已经写了默认值，可以直接运行。

### 3. 打包

在项目根目录执行：

```powershell
& "D:\Program Files\env\apache-maven-3.9.16\bin\mvn.cmd" clean package -DskipTests
```

打包成功后会生成：

```text
demo-ws/target/demo-ws.war
demo-portlet/target/demo-portlet.war
```

### 4. 部署到 Tomcat

把两个 WAR 放到 Tomcat 的 `webapps` 目录：

```text
{TOMCAT_HOME}/webapps/demo-ws.war
{TOMCAT_HOME}/webapps/demo-portlet.war
```

启动 Tomcat 后，WAR 名称通常决定 context path：

- `demo-ws.war` -> `/demo-ws`
- `demo-portlet.war` -> `/demo-portlet`

### 5. 验证

访问页面：

```text
http://localhost:8080/demo-portlet/index.xhtml
```

点击“查询资产”，页面应显示两条资产数据，来源字段为 `hibernate-h2`。

也可以直接访问 REST 接口：

```text
http://localhost:8080/demo-ws/api/rest/assets
```

## 如何新增一个 REST 接口

这个项目推荐按“共享契约 -> 后端实现 -> Spring/CXF 注册 -> 前端 backing bean -> 页面绑定”的顺序写。下面用项目里的资产查询接口作为例子。

### 1. 在 `demo-api` 定义 DTO

文件：`demo-api/src/main/java/com/example/demo/api/AssetDto.java`

DTO 用于前后端传输数据：

```java
public class AssetDto implements Serializable {
    private Long id;
    private String name;
    private String status;
    private String source;

    public AssetDto() {
    }

    public AssetDto(Long id, String name, String status, String source) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.source = source;
    }

    // getters and setters
}
```

### 2. 在 `demo-api` 定义 REST 契约

文件：`demo-api/src/main/java/com/example/demo/api/AssetRestClient.java`

```java
@Path("/assets")
@Produces(MediaType.APPLICATION_JSON)
public interface AssetRestClient {

    @GET
    List<AssetDto> listAssets();
}
```

这里的接口有两层作用：

- `demo-portlet` 用它生成 CXF JAX-RS client
- `demo-ws` 的资源类实现它，保证服务端和客户端契约一致

### 3. 在 `demo-ws` 定义 Hibernate 实体

文件：`demo-ws/src/main/java/com/example/demo/ws/entity/AssetEntity.java`

```java
@Entity
@Table(name = "assets")
public class AssetEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String source;

    // constructors, getters and setters
}
```

实体类会被 `LocalSessionFactoryBean` 扫描：

```xml
<property name="packagesToScan">
  <list>
    <value>com.example.demo.ws.entity</value>
  </list>
</property>
```

### 4. 在 `demo-ws` 写服务层

文件：`demo-ws/src/main/java/com/example/demo/ws/service/AssetService.java`

```java
public class AssetService {

    private SessionFactory sessionFactory;
    private TransactionTemplate transactionTemplate;

    public List<AssetDto> listAssets() {
        return transactionTemplate.execute(status -> sessionFactory.getCurrentSession()
                .createQuery("from AssetEntity order by id", AssetEntity.class)
                .getResultList()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList()));
    }

    private AssetDto toDto(AssetEntity entity) {
        return new AssetDto(entity.getId(), entity.getName(), entity.getStatus(), entity.getSource());
    }
}
```

这里用 `TransactionTemplate` 包住 Hibernate 查询，保证 `getCurrentSession()` 能拿到当前事务里的 Session。

### 5. 在 `demo-ws` 写 REST 实现类

文件：`demo-ws/src/main/java/com/example/demo/ws/rest/AssetRestResource.java`

```java
public class AssetRestResource implements AssetRestClient {

    private AssetService assetService;

    @Override
    public List<AssetDto> listAssets() {
        return assetService.listAssets();
    }

    public void setAssetService(AssetService assetService) {
        this.assetService = assetService;
    }
}
```

### 6. 在 `demo-ws` Spring XML 注册服务

文件：`demo-ws/src/main/resources/spring/applicationContext.xml`

```xml
<bean id="assetService" class="com.example.demo.ws.service.AssetService" init-method="initialize">
  <property name="sessionFactory" ref="sessionFactory"/>
  <property name="transactionTemplate" ref="transactionTemplate"/>
  <property name="assetPrefix" value="${demo.asset.prefix:AST-}"/>
</bean>

<bean id="assetRestResource" class="com.example.demo.ws.rest.AssetRestResource">
  <property name="assetService" ref="assetService"/>
</bean>
```

文件：`demo-ws/src/main/webapp/WEB-INF/cxf-servlet.xml`

```xml
<jaxrs:server id="assetRestServer" address="/rest">
  <jaxrs:serviceBeans>
    <ref bean="assetRestResource"/>
  </jaxrs:serviceBeans>
  <jaxrs:providers>
    <bean class="com.fasterxml.jackson.jaxrs.json.JacksonJsonProvider"/>
  </jaxrs:providers>
</jaxrs:server>
```

`CXFServlet` 在 `web.xml` 中映射到 `/api/*`，所以最终地址是：

```text
/demo-ws/api/rest/assets
```

### 7. 在 `demo-portlet` 注册前端 REST client

文件：`demo-portlet/src/main/resources/spring/applicationContext.xml`

```xml
<jaxrs:client id="assetRestClient"
              address="${demo.ws.base-url:http://localhost:8080/demo-ws}/api/rest"
              serviceClass="com.example.demo.api.AssetRestClient">
  <jaxrs:providers>
    <bean class="com.fasterxml.jackson.jaxrs.json.JacksonJsonProvider"/>
  </jaxrs:providers>
</jaxrs:client>

<bean id="assetQueryBean" class="com.example.demo.portlet.web.AssetQueryBean" scope="request">
  <property name="assetRestClient" ref="assetRestClient"/>
</bean>
```

### 8. 在 backing bean 调用接口

文件：`demo-portlet/src/main/java/com/example/demo/portlet/web/AssetQueryBean.java`

```java
public String queryAssets() {
    try {
        assets = assetRestClient.listAssets();
        message = "查询成功，共 " + assets.size() + " 条资产";
    } catch (Exception ex) {
        assets = Collections.emptyList();
        message = "查询失败: " + ex.getMessage();
    }
    return null;
}
```

### 9. 在 JSF 页面绑定按钮和表格

文件：`demo-portlet/src/main/webapp/index.xhtml`

```xml
<p:commandButton value="查询资产"
                 icon="pi pi-search"
                 action="#{assetQueryBean.queryAssets}"
                 update="messages assetsPanel statusText"/>

<p:dataTable value="#{assetQueryBean.assets}"
             var="asset"
             rendered="#{not empty assetQueryBean.assets}">
  <p:column headerText="ID">
    <h:outputText value="#{asset.id}"/>
  </p:column>
  <p:column headerText="名称">
    <h:outputText value="#{asset.name}"/>
  </p:column>
  <p:column headerText="状态">
    <h:outputText value="#{asset.status}"/>
  </p:column>
  <p:column headerText="来源">
    <h:outputText value="#{asset.source}"/>
  </p:column>
</p:dataTable>
```

点击按钮后，JSF 会执行后端 backing bean 方法，并局部刷新页面区域。

## 新增接口时的检查清单

1. `demo-api` 是否新增了 DTO 和 REST interface
2. `demo-ws` 是否有对应的 resource 实现类
3. `demo-ws` 的 Spring XML 是否注册了 resource 和 service
4. `cxf-servlet.xml` 的 JAX-RS server 是否能扫描或引用到 resource
5. `demo-portlet` 是否配置了对应的 `jaxrs:client`
6. backing bean 是否注入 client 并暴露页面所需字段
7. JSF 页面按钮的 `action` 和 `update` 是否写对
8. Tomcat 中两个 WAR 的 context path 是否和配置中的 URL 一致

## 常见排查

- 404 on `/api/rest/assets`
  - 检查 WAR 名称和 context path
  - 检查 `CXFServlet` 是否映射到 `/api/*`
  - 检查 `cxf-servlet.xml` 里 JAX-RS server 的 `address`
- 404 on `index.xhtml`
  - 检查 `FacesServlet` 是否映射到 `*.xhtml`
  - 检查 `demo-portlet` 是否成功部署
- 500 with property placeholder error
  - 检查 `/etc/demo/*.properties` 是否存在
  - 或先使用 Spring XML 中的默认值运行
- JSON 反序列化失败
  - 检查 CXF JAX-RS client/server 是否都注册了 Jackson provider
  - 检查 DTO 是否有无参构造方法和 getter/setter
- Hibernate Session 相关错误
  - 检查 `transactionTemplate` 是否包住了查询逻辑
  - 检查 `hibernate.current_session_context_class` 是否配置为 `org.springframework.orm.hibernate5.SpringSessionContext`
- SOAP client 连接失败
  - 检查 `demo.downstream.layout-service-url`
  - 检查同一个 Tomcat 中 `demo-ws` 是否已启动
