package com.psbc.lease.common.mail;


import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.SimpleEmail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@EnableConfigurationProperties(QqMailProperties.class)
@ConditionalOnProperty(name = "qqmail.access-code")  // 只有当属性存在时，该配置类才会生效
public class QqMailConfiguration {
    @Autowired
    private QqMailProperties properties;

    @Bean
    public SimpleEmail mailSender() {
        try {
            SimpleEmail mail = new SimpleEmail();
            mail.setHostName(properties.getHost());//发送邮件的服务器
            mail.setAuthentication(properties.getUsername(), properties.getAccessCode());//刚刚记录的授权码，是开启SMTP的密码
            mail.setFrom(properties.getUsername(),"test");  //发送邮件的邮箱和发件人
            mail.setSSLOnConnect(true); //使用安全链接
            //System.out.println("email"+email);
            mail.setSubject("【验证码】");//设置邮件的主题

            return mail;
        } catch (EmailException e) {
            throw new RuntimeException(e);
        }
    }
}
