package com.warehouse.controller;

import com.warehouse.common.result.Result;
import com.warehouse.service.InventoryService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) String alert) {
        return Result.success(inventoryService.page(current, size, keyword, alert));
    }

    @GetMapping("/warning")
    public Result<?> warning() {
        return Result.success(inventoryService.listWarning());
    }

    @GetMapping("/stats")
    public Result<?> stats() {
        return Result.success(inventoryService.stats());
    }

    @PutMapping("/warning/{goodsId}")
    public Result<?> updateWarning(@PathVariable Long goodsId, @RequestBody WarningReq req) {
        inventoryService.updateWarning(goodsId, req.getWarningMin(), req.getWarningMax());
        return Result.success("更新成功");
    }

    @Data
    static class WarningReq {
        private Integer warningMin;
        private Integer warningMax;
    }
}
