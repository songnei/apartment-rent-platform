package com.psbc.lease.common.exception;


import com.psbc.lease.common.result.ResultCodeEnum;
import lombok.Data;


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
