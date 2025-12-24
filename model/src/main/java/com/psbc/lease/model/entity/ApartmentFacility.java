package com.psbc.lease.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Schema(description = "公寓&配套关系")
@TableName(value = "apartment_facility")
@Data
@Builder // @Builder提供一种灵活的方式来创建对象，尤其是在对象的构造参数较多时。通过链式调用的方式设置属性，最后调用 build() 方法创建
public class ApartmentFacility extends BaseEntity {
    // serialVersionUID 是 Java 序列化机制中的一个特殊字段，用于标识序列化类的版本号。
    // 它的主要作用是确保在进行序列化和反序列化时，类的版本一致，以避免兼容性问题
    // 具体来说，当一个类实现 Serializable 接口时，serialVersionUID 用于验证序列化对象和反序列化对象的类是否兼容。
    // 如果类的 serialVersionUID 不同，Java 将不会进行反序列化，从而避免版本不一致导致的问题
    private static final long serialVersionUID = 1L;

    @Schema(description = "公寓id")
    @TableField(value = "apartment_id")
    private Long apartmentId;

    @Schema(description = "设施id")
    @TableField(value = "facility_id")
    private Long facilityId;
}