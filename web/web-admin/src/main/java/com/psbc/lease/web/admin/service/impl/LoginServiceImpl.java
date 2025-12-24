package com.psbc.lease.web.admin.service.impl;

import com.psbc.lease.common.exception.LeaseException;
import com.psbc.lease.common.result.ResultCodeEnum;
import com.psbc.lease.common.utils.JwtUtil;
import com.psbc.lease.model.entity.SystemUser;
import com.psbc.lease.model.enums.BaseStatus;
import com.psbc.lease.web.admin.mapper.SystemUserMapper;
import com.psbc.lease.web.admin.service.LoginService;
import com.psbc.lease.web.admin.vo.login.CaptchaVo;
import com.psbc.lease.web.admin.vo.login.LoginVo;
import com.psbc.lease.web.admin.vo.system.user.SystemUserInfoVo;
import com.wf.captcha.SpecCaptcha;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import static com.psbc.lease.common.constant.RedisConstant.ADMIN_LOGIN_CAPTCHA_TTL_SEC;
import static com.psbc.lease.common.constant.RedisConstant.ADMIN_LOGIN_PREFIX;

@Service
public class LoginServiceImpl implements LoginService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private SystemUserMapper systemUserMapper;

    @Override
    public CaptchaVo getCaptcha() {
        SpecCaptcha specCaptcha = new SpecCaptcha(130, 48, 4);
        String captcha = specCaptcha.text().toLowerCase();
        String key = ADMIN_LOGIN_PREFIX + UUID.randomUUID();
        // 保存至redis
        stringRedisTemplate.opsForValue().set(key, captcha, ADMIN_LOGIN_CAPTCHA_TTL_SEC, TimeUnit.SECONDS);
        return new CaptchaVo(specCaptcha.toBase64(), key);
    }

    @Override
    public String login(LoginVo loginVo) {
        // 检查验证码是否存在
        if (loginVo.getCaptchaCode() == null) {
            throw new LeaseException(ResultCodeEnum.ADMIN_CAPTCHA_CODE_NOT_FOUND);
        }
        // 获得验证码并验证
        String captcha = stringRedisTemplate.opsForValue().get(loginVo.getCaptchaKey());
        if (captcha == null) {
            throw new LeaseException(ResultCodeEnum.ADMIN_CAPTCHA_CODE_EXPIRED);
        }
        if (!captcha.equalsIgnoreCase(loginVo.getCaptchaCode())) {
            throw new LeaseException(ResultCodeEnum.ADMIN_CAPTCHA_CODE_ERROR);
        }
        // 验证用户
        SystemUser systemUser = systemUserMapper.selectOneByUsername(loginVo.getUsername());
        if (systemUser == null) { //  用户是否存在
            throw new LeaseException(ResultCodeEnum.ADMIN_ACCOUNT_NOT_EXIST_ERROR);
        }
        if (systemUser.getStatus() == BaseStatus.DISABLE) {  // 用户是否被禁
            throw new LeaseException(ResultCodeEnum.ADMIN_ACCOUNT_DISABLED_ERROR);
        }
        if (!systemUser.getPassword().equals(DigestUtils.md5Hex(loginVo.getPassword()))) {  // 验证密码
            throw new LeaseException(ResultCodeEnum.ADMIN_ACCOUNT_ERROR);
        }

        return new JwtUtil().createToken(systemUser.getId(), systemUser.getUsername());
    }

    @Override
    public SystemUserInfoVo getLoginUserInfo(Long userId) {
        SystemUser systemUser = systemUserMapper.selectById(userId);
        SystemUserInfoVo systemUserInfoVo = new SystemUserInfoVo();
        systemUserInfoVo.setName(systemUser.getName());
        systemUserInfoVo.setAvatarUrl(systemUser.getAvatarUrl());
        return systemUserInfoVo;
    }
}
