package com.psbc.lease.web.app.service;

import com.psbc.lease.model.entity.LeaseAgreement;
import com.baomidou.mybatisplus.extension.service.IService;
import com.psbc.lease.web.app.vo.agreement.AgreementDetailVo;
import com.psbc.lease.web.app.vo.agreement.AgreementItemVo;

import java.util.List;

/**
* @author liubo
* @description 针对表【lease_agreement(租约信息表)】的数据库操作Service
* @createDate 2023-07-26 11:12:39
*/
public interface LeaseAgreementService extends IService<LeaseAgreement> {
    List<AgreementItemVo> listItemByEmail(String username);

    AgreementDetailVo getDetailById(Long id);
}
