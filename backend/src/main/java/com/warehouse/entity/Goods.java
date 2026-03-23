package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("goods")
public class Goods {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long categoryId;
    private String name;
    private String sku;
    private String unit;
    private String specs;
    private String barcode;
    private String remark;
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 关联字段（非数据库列）
    @TableField(exist = false)
    private String categoryName;
    @TableField(exist = false)
    private Integer quantity;
    @TableField(exist = false)
    private String location;
    @TableField(exist = false)
    private Integer warningMin;
    @TableField(exist = false)
    private Integer warningMax;
}
