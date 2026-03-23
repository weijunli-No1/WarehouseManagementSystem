package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("outbound_order")
public class OutboundOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long goodsId;
    private Integer quantity;
    private String recipient;
    private Long operatorId;
    private String status;
    private Long approverId;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime approveTime;

    @TableField(exist = false)
    private String goodsName;
    @TableField(exist = false)
    private String goodsSku;
    @TableField(exist = false)
    private String operatorName;
    @TableField(exist = false)
    private String approverName;
}
