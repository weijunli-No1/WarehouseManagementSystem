package com.warehouse.controller;

import com.warehouse.common.result.Result;
import com.warehouse.entity.Replenishment;
import com.warehouse.service.ReplenishmentService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/replenishment")
@RequiredArgsConstructor
public class ReplenishmentController {

    private final ReplenishmentService replenishmentService;

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String status) {
        return Result.success(replenishmentService.page(current, size, status));
    }

    @PostMapping
    public Result<?> create(@RequestBody Replenishment r, Authentication auth) {
        replenishmentService.create(r, (Long) auth.getPrincipal());
        return Result.success("申请已提交");
    }

    @PutMapping("/{id}/approve")
    public Result<?> approve(@PathVariable Long id, @RequestBody ApproveReq req, Authentication auth) {
        replenishmentService.approve(id, req.isApproved(), (Long) auth.getPrincipal());
        return Result.success(req.isApproved() ? "已批准" : "已拒绝");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        replenishmentService.delete(id);
        return Result.success("删除成功");
    }

    @Data
    static class ApproveReq { private boolean approved; }
}
