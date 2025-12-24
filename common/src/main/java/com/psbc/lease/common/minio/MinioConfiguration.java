package com.psbc.lease.common.minio;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MinioProperties.class)  // 获取配置文件对应属性方式一
//@ConfigurationPropertiesScan("com.psbc.lease.common.minio") // 获取配置文件对应属性方式二
@ConditionalOnProperty(name = "minio.endpoint")  // 只有当`minio.endpoint`属性存在时，该配置类才会生效
public class MinioConfiguration {
    // 获取配置文件对应属性的方法一
    // @Value("${minio.endpoint}")
    // private String endpoint;

    // 获取配置文件对应属性的方法二
    @Autowired
    private MinioProperties minioProperties;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(minioProperties.getEndpoint())
                .credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey())
                .build();
    }
}
