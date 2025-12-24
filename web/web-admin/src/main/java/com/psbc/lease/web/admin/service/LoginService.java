package com.psbc.lease.web.admin.service;

import com.psbc.lease.web.admin.vo.login.CaptchaVo;
import com.psbc.lease.web.admin.vo.login.LoginVo;
import com.psbc.lease.web.admin.vo.system.user.SystemUserInfoVo;

public interface LoginService {

    CaptchaVo getCaptcha();

    String login(LoginVo loginVo);

    SystemUserInfoVo getLoginUserInfo(Long userId);
}
