package com.psbc.lease.web.admin.controller.apartment;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.psbc.lease.common.result.Result;
import com.psbc.lease.model.entity.PaymentType;
import com.psbc.lease.web.admin.service.PaymentTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@Tag(name = "支付方式管理")
@RequestMapping("/admin/payment")  // 将任意HTTP请求映射到控制器方法上
@RestController  // @RestController 适用于构建 RESTful 风格的 API，其中每个方法的返回值会直接序列化为 JSON 或 XML 数据并发送给客户端。
public class PaymentTypeController {
    @Autowired
    private PaymentTypeService paymentTypeService;

    @Operation(summary = "查询全部支付方式列表")
    @GetMapping("list")
    public Result<List<PaymentType>> listPaymentType() {
        // 构造一个QueryWrapper，过滤掉逻辑删除的支付方式
        // LambdaQueryWrapper<PaymentType> queryWrapper = new LambdaQueryWrapper<>();
        // queryWrapper.eq(PaymentType::getIsDeleted, 0);
        // 装配QueryWrapper，并进行查询
        // List<PaymentType> list = paymentTypeService.list(queryWrapper);
        // 配置了逻辑删除注解，无需QueryWrapper（只对通用service有效）
        List<PaymentType> list = paymentTypeService.list();
        return Result.ok(list);
    }

    // @RequestBody 用来接收前端传递给后端的json字符串中的数据（反序列化）
    @Operation(summary = "保存或更新支付方式")
    @PostMapping("saveOrUpdate")
    public Result saveOrUpdatePaymentType(@RequestBody PaymentType paymentType) {
        // 当参数id为空时save，不为空时update
        paymentTypeService.saveOrUpdate(paymentType);
        return Result.ok();
    }

    @Operation(summary = "根据ID删除支付方式")
    @DeleteMapping("deleteById")
    public Result deletePaymentById(@RequestParam Long id) {
        paymentTypeService.removeById(id);  // 逻辑删除
        return Result.ok();
    }
}















