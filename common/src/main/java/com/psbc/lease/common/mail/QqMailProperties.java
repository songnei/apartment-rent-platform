package com.psbc.lease.common.mail;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


@Data
@ConfigurationProperties(prefix = "qqmail")
public class QqMailProperties {
    private String accessCode;
    private String host;
    private String username;
}
