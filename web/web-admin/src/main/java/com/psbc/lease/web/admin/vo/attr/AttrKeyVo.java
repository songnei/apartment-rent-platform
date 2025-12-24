package com.psbc.lease.web.admin.vo.attr;

import com.psbc.lease.model.entity.AttrKey;
import com.psbc.lease.model.entity.AttrValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;


// AttrKeyVo 继承了 AttrKey，因此不需要再设置属性名称，而是只需要属性值
@Data
public class AttrKeyVo extends AttrKey {
    @Schema(description = "属性value列表")
    private List<AttrValue> attrValueList;
}
