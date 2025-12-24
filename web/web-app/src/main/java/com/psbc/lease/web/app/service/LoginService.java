package com.psbc.lease.web.app.service;

import com.psbc.lease.web.app.vo.user.LoginVo;
import com.psbc.lease.web.app.vo.user.UserInfoVo;

public interface LoginService {
    void getCode(String email);

    String login(LoginVo loginVo);

    UserInfoVo getUserInfoById(Long userId);
}
