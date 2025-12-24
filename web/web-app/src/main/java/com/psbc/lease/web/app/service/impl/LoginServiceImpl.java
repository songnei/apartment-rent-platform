package com.psbc.lease.web.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.psbc.lease.common.constant.RedisConstant;
import com.psbc.lease.common.exception.LeaseException;
import com.psbc.lease.common.result.ResultCodeEnum;
import com.psbc.lease.common.utils.CaptchaUtil;
import com.psbc.lease.common.utils.JwtUtil;
import com.psbc.lease.model.entity.UserInfo;
import com.psbc.lease.model.enums.BaseStatus;
import com.psbc.lease.web.app.mapper.UserInfoMapper;
import com.psbc.lease.web.app.service.LoginService;
import com.psbc.lease.web.app.service.UserInfoService;
import com.psbc.lease.web.app.vo.user.LoginVo;
import com.psbc.lease.web.app.vo.user.UserInfoVo;
import org.apache.commons.mail.EmailException;
import org.apache.commons.mail.SimpleEmail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;


@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private SimpleEmail mail;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private UserInfoService userInfoService;

    private boolean isBuildMime = false;

    @Override
    public void getCode(String email) {
        // 检查 email 是否为空
        if (email == null || email.trim().equals("")) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_EMAIL_EMPTY);
        }
        // 检查 email 是否合法
        if (!Pattern.matches("^(\\w+([-.][A-Za-z0-9]+)*){3,18}@\\w+([-.][A-Za-z0-9]+)*\\.\\w+([-.][A-Za-z0-9]+)*$", email)) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_EMAIL_ERROR);
        }
        // 检查Redis中是否已经存在该邮箱的key
        String key = RedisConstant.APP_LOGIN_PREFIX + email;
        boolean hasKey = stringRedisTemplate.hasKey(key);
        if (hasKey) {
            //若存在，则检查其存在的时间
            Long expire = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
            if (RedisConstant.APP_LOGIN_CODE_TTL_SEC - expire < RedisConstant.APP_LOGIN_CODE_RESEND_TIME_SEC) {
                //若存在时间不足一分钟，响应发送过于频繁
                throw new LeaseException(ResultCodeEnum.APP_SEND_CODE_TOO_OFTEN);
            }
        }
        try {
            System.out.println(this.isBuildMime);
            // 生成验证码
            String captcha = CaptchaUtil.achieveCode();
            // 放到redis
            stringRedisTemplate.opsForValue().set(key, captcha.toLowerCase(), RedisConstant.APP_LOGIN_CODE_TTL_SEC, TimeUnit.SECONDS);
            // 发送验证码
            mail.addTo(email);//接收的邮箱
            // 设置消息体
            mail.setMsg("尊敬的用户:你好!\n 您的验证码为:" + captcha + "\n"+"     (有效期为一分钟)");//设置邮件的内容
            // 发送消息
            if (!isBuildMime) {
                mail.buildMimeMessage();
                isBuildMime = true;
            }
            mail.sendMimeMessage();

        } catch (EmailException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String login(LoginVo loginVo) {
        //1.判断邮箱和验证码是否为空
        if (!StringUtils.hasText(loginVo.getEmail())) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_EMAIL_EMPTY);
        }
        if (!StringUtils.hasText(loginVo.getCode())) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EMPTY);
        }
        //2.校验验证码
        String key = RedisConstant.APP_LOGIN_PREFIX + loginVo.getEmail();
        String code = stringRedisTemplate.opsForValue().get(key);
        if (code == null) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_EXPIRED);
        }
        if (!code.equalsIgnoreCase(loginVo.getCode())) {
            throw new LeaseException(ResultCodeEnum.APP_LOGIN_CODE_ERROR);
        }
        //3.判断用户是否存在
        LambdaQueryWrapper<UserInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserInfo::getPhone, loginVo.getEmail());
        UserInfo userInfo = userInfoService.getOne(queryWrapper);
        //4.不存在则注册（创建用户）
        if (userInfo == null) {
            userInfo = new UserInfo();
            userInfo.setPhone(loginVo.getEmail());
            userInfo.setStatus(BaseStatus.ENABLE);
            userInfo.setNickname("用户-"+loginVo.getEmail().substring(0, 4));
            userInfoService.save(userInfo);
        }
        //5.判断用户是否被禁
        if (userInfo.getStatus().equals(BaseStatus.DISABLE)) {
            throw new LeaseException(ResultCodeEnum.APP_ACCOUNT_DISABLED_ERROR);
        }
        //5.创建并返回TOKEN
        return new JwtUtil().createToken(userInfo.getId(), userInfo.getPhone());
    }

    @Override
    public UserInfoVo getUserInfoById(Long userId) {
        UserInfo userInfo = userInfoService.getById(userId);
        return new UserInfoVo(userInfo.getNickname(), userInfo.getAvatarUrl());
    }
}
