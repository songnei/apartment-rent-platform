package com.psbc.lease.model.enums;


// BaseEnum 各种状态的枚举类
// 由于许多环节需要使用的枚举类，为了方便维护，将其抽象出一个接口便于统一管理
// 与 com.psbc.lease.common.result.ResultCodeEnum 枚举类不同的是，该类没有使用接口。
public interface BaseEnum {
    Integer getCode();
    String getName();
}
