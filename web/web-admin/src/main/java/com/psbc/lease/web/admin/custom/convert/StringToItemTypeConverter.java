package com.psbc.lease.web.admin.custom.convert;

import com.psbc.lease.model.enums.ItemType;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;


// StringToItemTypeConverter 自定义类型转换方法。之后还需要在 WebMvcConfiguration 类里注册
@Component
public class StringToItemTypeConverter implements Converter<String, ItemType> {
    @Override
    public ItemType convert(String code) {
        ItemType[] values = ItemType.values();
        for (ItemType itemType : values) {
            if (itemType.getCode().equals(Integer.valueOf(code))) {
                return itemType;
            }
        }
        throw new IllegalArgumentException("code: " + code + "非法");
    }
}
