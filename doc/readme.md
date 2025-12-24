# 尚庭公寓

> 参考链接：  
> [B站视频-尚庭公寓](https://www.bilibili.com/video/BV1At421K7gP?p=85&vd_source=1327b245c9ea166c3e24fa89164683ab)  
> [百度网盘资料](https://pan.baidu.com/s/18gU7FbbHdv9vRLnPIywl2g?pwd=yyds)  

# 1. 项目结构
按照如下目录结构创建一个多模块的Maven工程。

```txt
lease
├── common（公共模块——工具类、公用配置等）
│   ├── pom.xml
│   └── src
├── model（数据模型——与数据库相对应地实体类）
│   ├── pom.xml
│   └── src
├── web（Web模块）
│   ├── pom.xml
│   ├── web-admin（后台管理系统Web模块——包含mapper、service、controller）
│   │   ├── pom.xml
│   │   └── src
│   └── web-app（移动端Web模块——包含mapper、service、controller）
│       ├── pom.xml
│       └── src
└── pom.xml
```

# 2. 项目初始化配置
首先进行项目的初始化配置

## 2.1 为 `web/pom.xml` 添加依赖
由于 Web 模块使用了公共模块 `common` 和 `model`，因此需要添加对应的依赖项：
```xml
<dependencies>
    <dependency>
        <groupId>com.psbc</groupId>
        <artifactId>common</artifactId>
        <version>1.0-SNAPSHOT</version>
    </dependency>
    <dependency>
        <groupId>com.psbc</groupId>
        <artifactId>model</artifactId>
        <version>1.0-SNAPSHOT</version>
    </dependency>
</dependencies>
```

## 2.2 SpringBoot 配置
本项目基于SpringBoot框架，需要进行相应的配置。
### 2.2.1 配置父工程 `pom` 文件
在**父工程**的pom.xml文件中增加如下内容

```xml
<!-- 继承Spring Boot父项目 -->
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.0.5</version>
</parent>

<!-- 注意：直接替换pom文件中原有的properties -->
<properties>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <mybatis-plus.version>3.5.3.1</mybatis-plus.version>
    <swagger.version>2.9.2</swagger.version>
    <jwt.version>0.11.2</jwt.version>
    <easycaptcha.version>1.6.2</easycaptcha.version>
    <minio.version>8.2.0</minio.version>
    <knife4j.version>4.1.0</knife4j.version>
    <aliyun.sms.version>2.0.23</aliyun.sms.version>
</properties>

<!--配置dependencyManagement统一管理依赖版本-->
<dependencyManagement>
    <dependencies>
        <!--mybatis-plus-->
        <!--官方文档：https://baomidou.com/pages/bab2db/ -->
        <dependency>
            <groupId>com.baomidou</groupId>
            <artifactId>mybatis-plus-boot-starter</artifactId>
            <version>${mybatis-plus.version}</version>
        </dependency>

        <!--knife4j文档-->
        <!--官方文档：https://doc.xiaominfo.com/docs/quick-start -->
        <dependency>
            <groupId>com.github.xiaoymin</groupId>
            <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
            <version>${knife4j.version}</version>
        </dependency>

        <!--JWT登录认证相关-->
        <!--官方文档：https://github.com/jwtk/jjwt#install-jdk-maven -->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-api</artifactId>
            <version>${jwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-impl</artifactId>
            <scope>runtime</scope>
            <version>${jwt.version}</version>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt-jackson</artifactId>
            <scope>runtime</scope>
            <version>${jwt.version}</version>
        </dependency>

        <!--图形验证码-->
        <!--官方文档：https://gitee.com/ele-admin/EasyCaptcha -->
        <dependency>
            <groupId>com.github.whvcse</groupId>
            <artifactId>easy-captcha</artifactId>
            <version>${easycaptcha.version}</version>
        </dependency>

        <!--对象存储，用于存储图像等非结构化数据-->
        <!--官方文档：https://min.io/docs/minio/linux/developers/minio-drivers.html?ref=docs#java-sdk -->
        <dependency>
            <groupId>io.minio</groupId>
            <artifactId>minio</artifactId>
            <version>${minio.version}</version>
        </dependency>

        <!--阿里云短信客户端，用于发送短信验证码-->
        <!--官方文档：https://help.aliyun.com/document_detail/215759.html?spm=a2c4g.215759.0.0.49f32807f4Yc0y -->
        <dependency>
            <groupId>com.aliyun</groupId>
            <artifactId>dysmsapi20170525</artifactId>
            <version>${aliyun.sms.version}</version>
        </dependency>
    </dependencies>
</dependencyManagement>
```
### 2.2.2 配置 `web` 模块 `pom`
* 依赖
```xml
<!--包含spring web相关依赖-->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!--包含spring test相关依赖-->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

* 插件
```xml
<!-- Spring Boot Maven插件，用于打包可执行的JAR文件 -->
<build>
    <plugins>
        <plugin>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
    </plugins>
</build>
```

### 2.2.3 配置 `web-admin` 和 `web-app`
* 创建并配置 `application.yml`
* 创建并配置 `springboot` 启动类  
  在**web-admin模块**下创建`com.psbc.lease.AdminWebApplication`类，内容如下：
```java
@SpringBootApplication
public class AdminWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminWebApplication.class, args);
    }
}
```

## 2.3 MyBatis-Plus 配置
Mybatis-Plus为公用工具，故将其配置于 **common模块** 。

### 2.3.1 `pom` 文件配置
在 **common模块** 和在 **model模块** 的pom.xml文件中增加如下内容：
```xml
<!--common & model-->
<!--mybatis-plus-->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
</dependency>

<!--common-->
<!--mysql驱动-->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
</dependency>
```

### 2.3.2 创建配置类
在 `common` 模块下创建 `com.psbc.lease.common.mybatisplus.MybatisPlusConfiguration` 类（使用统一扫描的方法）
```java
@Configuration
@MapperScan("com.psbc.lease.web.*.mapper")
public class MybatisPlusConfiguration {
  
}
```

## 2.4 Knife4j 配置
配置日志组件

### 2.4.1 `pom` 配置
在 **web 模块** 和 **model 模块** 的 `pom.xml` 添加相关依赖
```xml
<dependency>
    <groupId>com.github.xiaoymin</groupId>
    <artifactId>knife4j-openapi3-jakarta-spring-boot-starter</artifactId>
</dependency>
```

### 2.4.2 创建配置类
后台管理系统和移动端的接口配置并不相同，所以需各自编写一个配置类。  
* 在 **web-admin模块** 下创建 `com.psbc.lease.web.admin.custom.config.Knife4jConfiguration` 类


* 在 **web-app模块** 下创建

## 2.5 基础代码
在完成上述配置后，便可使用一些逆向工具自动生成基础代码了（例如实体类、mapper、service等），
在使用Mybatis-Plus作为存储层框架时，推荐使用IDEA中的[Mybatis X](https://baomidou.com/pages/ba5b24/)插件。
除了可自动生成这些代码，也可直接导入代码。  

| 导入代码    | 模块      | 包名/路径                                   | 说明                                   |  
| ----------- | --------- |-----------------------------------------| -------------------------------------- |  
| 实体类      | model     | `com.psbc.lease.model.entity`           | 与数据库表一一对应                     |  
| 枚举类      | model     | `com.psbc.lease.model.enums`            | 实体类中的某些状态类字段，使用枚举类型 |  
| mapper接口  | web-admin | `com.psbc.lease.web.admin.mapper`       | 略                                     |  
| mapper xml  | web-admin | src/main/resources/mapper               | 略                                     |  
| service     | web-admin | `com.psbc.lease.web.admin.service`      | 略                                     |  
| serviceImpl | web-admin | `com.psbc.lease.web.admin.service.impl` | 略                                     |  


| 导入代码   | 模块      | 包名/路径                                | 说明                                                |
| ---------- | --------- | ---------------------------------------- | --------------------------------------------------- |
| controller | web-admin | `com.psbc.lease.web.admin.controller` | 略                                                  |
| vo         | web-admin | `com.psbc.lease.web.admin.vo`         | View Object，用于封装或定义接口接受及返回的数据结构 |
| result     | common    | `com.psbc.lease.common.result`        | 统一定义接口返回的数据结构                          |

导入完成后，便可启动SpringBoot项目，并访问接口文档了，Knife4j文档的url为：http://localhost:18080/doc.html

# 3. 异常处理
## 3.1 全局异常处理
使用 **Spring MVC** 提供的全局异常处理功能，可以将所有处理异常的逻辑集中起来，
进而统一处理所有异常，使代码更容易维护。

在**common模块**中创建`com.atguigu.lease.common.exception.GlobalExceptionHandler`类，内容如下

  ```java
  @ControllerAdvice  // 用于声明处理全局Controller方法异常的类
  public class GlobalExceptionHandler {
  
      @ExceptionHandler(Exception.class)  // 用于声明处理异常的方法，value属性用于声明该方法处理的异常类型
      @ResponseBody  // 表示将方法的返回值作为HTTP的响应体
      public Result error(Exception e){
          e.printStackTrace();
          return Result.fail();
      }
  }
  ```

**注意：**

  全局异常处理功能由SpringMVC提供，因此需要在**common模块**的`pom.xml`中引入如下依赖
  ```xml
  <!--spring-web-->
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
  </dependency>
  ```

定义了全局异常处理的，可以在 `controller` 层的方法中直接使用 **throws** 将异常抛出。

## 3. 自定义异常类
1. 自定义异常类  
   在**common模块**创建`com.atguigu.lease.common.exception.LeaseException`类
   ```java
    @Data
    public class LeaseException extends RuntimeException {
    private Integer code;
    
        // 构造方法
        public LeaseException(Integer code, String message) {
            super(message);
            this.code = code;
        }
    
        // 构造方法
        public LeaseException(ResultCodeEnum resultCodeEnum) {
            super(resultCodeEnum.getMessage());
            this.code = resultCodeEnum.getCode();
        }
    }
   ```
2. 修改全局异常处理类  
   在**common模块**的`com.atguigu.lease.common.exception.GlobalExceptionHandler`类中，增加自定义异常类的处理逻辑
   ```java
    @ExceptionHandler(LeaseException.class)
    @ResponseBody
    public Result error(LeaseException e){
        e.printStackTrace();
        return Result.fail(e.getCode(), e.getMessage());
    }
    ```

# 4. 逻辑删除、忽略特定字段与自动填充
## 4.1 逻辑删除
在实体类中的删除标识字段上增加 `@TableLogic` 注解。  
对于手动在Mapper.xml文件配置的sql不会生效，需要单独考虑。

## 4.2 忽略特定字段
在实体类中的相应字段添加 `@JsonIgnore` 注解，该字段就会在序列化时被忽略。

## 4.3 自动填充
1. 注意 **实体类** 中 `@TableField` 注解中的 `fill` 属性: `@TableField(value = "create_time", fill = FieldFill.INSERT)`
2. 配置自动填充的内容:  
   在**common模块**下创建`com.atguigu.lease.common.mybatisplus.MybatisMetaObjectHandler`类，内容如下：

    ```java
    @Component
    public class MybatisMetaObjectHandler implements MetaObjectHandler {
        @Override
        public void insertFill(MetaObject metaObject) {
            this.strictInsertFill(metaObject, "createTime", Date.class, new Date());
        }
    
        @Override
        public void updateFill(MetaObject metaObject) {
            this.strictUpdateFill(metaObject, "updateTime", Date.class, new Date());
        }
    }
    ```


# 5. 枚举类型转换


# 6. 定时任务
定时检查租约状态

# 7. 嵌套查询
使用Mybatis-Plus的分页插件进行分页查询时，如果结果需要使用`<collection>`进行映射，只能使用**[嵌套查询（Nested Select for Collection）](https://mybatis.org/mybatis-3/sqlmap-xml.html#nested-select-for-collection)**，而不能使用**[嵌套结果映射（Nested Results for Collection）](https://mybatis.org/mybatis-3/sqlmap-xml.html#nested-results-for-collection)**。

  **嵌套查询**和**嵌套结果映射**是Collection映射的两种方式，下面通过一个案例进行介绍

  例如有`room_info`和`graph_info`两张表，其关系为一对多，如下

  <img src="images/mybatis-一对多.drawio.svg" style="zoom:50%;" />

  现需要查询房间列表及其图片信息，期望返回的结果如下

  ```json
  [
      {
          "id": 1,
          "number": 201,
          "rent": 2000,
          "graphList": [
              {
                  "id": 1,
                  "url": "http://",
                  "roomId": 1
              },
              {
                  "id": 2,
                  "url": "http://",
                  "roomId": 1
              }
          ]
      },
      {
          "id": 2,
          "number": 202,
          "rent": 3000,
          "graphList": [
              {
                  "id": 3,
                  "url": "http://",
                  "roomId": 2
              },
              {
                  "id": 4,
                  "url": "http://",
                  "roomId": 2
              }
          ]
      }
  ]
  ```
  
  为得到上述结果，可使用以下两种方式
  
  - **嵌套结果映射**
  
    ```xml
    <select id="selectRoomPage" resultMap="RoomPageMap">
        select ri.id room_id,
               ri.number,
               ri.rent,
               gi.id graph_id,
               gi.url,
               gi.room_id
        from room_info ri
        left join graph_info gi on ri.id=gi.room_id
    </select>
    
    <resultMap id="RoomPageMap" type="RoomInfoVo" autoMapping="true">
        <id column="room_id" property="id"/>
        <collection property="graphInfoList" ofType="GraphInfo" autoMapping="true">
            <id column="graph_id" property="id"/>
        </collection>
    </resultMap>
    ```
  
    这种方式的执行原理如下图所示
  
    <img src="images/mybatis-嵌套结果映射.drawio.svg" style="zoom:50%;" />
  
  - **嵌套查询**
  
    ```xml
    <select id="selectRoomPage" resultMap="RoomPageMap">
        select id,
               number,
               rent
        from room_info
    </select>
    
    <resultMap id="RoomPageMap" type="RoomInfoVo" autoMapping="true">
        <id column="id" property="id"/>
        <collection property="graphInfoList" ofType="GraphInfo" select="selectGraphByRoomId" 				 	column="id"/>
    </resultMap>
    
    <select id="selectGraphByRoomId" resultType="GraphInfo">
        select id,
               url,
               room_id
        from graph_info
        where room_id = #{id}
    </select>
    ```
  
    这种方法使用两个独立的查询语句来获取一对多关系的数据。首先，Mybatis会执行主查询来获取`room_info`列表，然后对于每个`room_info`，Mybatis都会执行一次子查询来获取其对应的`graph_info`。
  
    <img src="images/mybatis-嵌套查询.drawio.svg" style="zoom:50%;" />
  
  若现在使用MybatisPlus的分页插件进行分页查询，假如查询的内容是第**1**页，每页**2**条记录，则上述两种方式的查询结果分别是
  
  - **嵌套结果映射**
  
    <img src="images/mybatis-分页查询-嵌套结果映射.drawio.svg" style="zoom:50%;" />
  
  - **嵌套查询**
  
    <img src="images/mybatis-分页查询-嵌套查询.drawio.svg" style="zoom:50%;" />
  
  显然**嵌套结果映射**的分页逻辑是存在问题的。
  

# 8. QueryWrapper 与 UpdateWrapper