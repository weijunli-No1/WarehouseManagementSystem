package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("stocktake_detail")
public class StocktakeDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private Long goodsId;
    private Integer systemQty;
    private Integer actualQty;
    private Integer diffQty;

    @TableField(exist = false)
    private String goodsName;
    @TableField(exist = false)
    private String goodsSku;
    @TableField(exist = false)
    private String goodsUnit;
}
