package com.warehouse.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("stocktake")
public class Stocktake {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskNo;
    private String status;
    private Long operatorId;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    private LocalDateTime finishTime;

    @TableField(exist = false)
    private String operatorName;
    @TableField(exist = false)
    private List<StocktakeDetail> details;
}
