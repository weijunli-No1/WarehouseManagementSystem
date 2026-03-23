package com.warehouse.controller;

import com.warehouse.common.result.Result;
import com.warehouse.entity.InboundOrder;
import com.warehouse.service.InboundService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inbound")
@RequiredArgsConstructor
public class InboundController {

    private final InboundService inboundService;

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String status,
                          @RequestParam(required = false) String keyword) {
        return Result.success(inboundService.page(current, size, status, keyword));
    }

    @PostMapping
    public Result<?> create(@RequestBody InboundOrder order, Authentication auth) {
        inboundService.create(order, (Long) auth.getPrincipal());
        return Result.success("申请已提交");
    }

    @PutMapping("/{id}/approve")
    public Result<?> approve(@PathVariable Long id, @RequestBody ApproveReq req, Authentication auth) {
        inboundService.approve(id, req.isApproved(), (Long) auth.getPrincipal());
        return Result.success(req.isApproved() ? "已审批通过" : "已拒绝");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        inboundService.delete(id);
        return Result.success("删除成功");
    }

    @Data
    static class ApproveReq { private boolean approved; }
}
