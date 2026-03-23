package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("inventory")
public class Inventory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long goodsId;
    private String location;
    private Integer quantity;
    private Integer warningMin;
    private Integer warningMax;
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String goodsName;
    @TableField(exist = false)
    private String goodsSku;
    @TableField(exist = false)
    private String goodsUnit;
    @TableField(exist = false)
    private String categoryName;
}
