package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("replenishment")
public class Replenishment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long goodsId;
    private Integer quantity;
    private String reason;
    private Long applicantId;
    private Long approverId;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime approveTime;

    @TableField(exist = false)
    private String goodsName;
    @TableField(exist = false)
    private String goodsSku;
    @TableField(exist = false)
    private Integer currentQty;
    @TableField(exist = false)
    private String applicantName;
    @TableField(exist = false)
    private String approverName;
}
