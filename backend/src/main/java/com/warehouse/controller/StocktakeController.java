package com.warehouse.controller;

import com.warehouse.common.result.Result;
import com.warehouse.entity.StocktakeDetail;
import com.warehouse.service.StocktakeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocktake")
@RequiredArgsConstructor
public class StocktakeController {

    private final StocktakeService stocktakeService;

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size) {
        return Result.success(stocktakeService.page(current, size));
    }

    @PostMapping
    public Result<?> create(Authentication auth) {
        return Result.success(stocktakeService.create((Long) auth.getPrincipal()));
    }

    @GetMapping("/{id}/details")
    public Result<?> details(@PathVariable Long id) {
        return Result.success(stocktakeService.getDetails(id));
    }

    @PutMapping("/{id}/submit")
    public Result<?> submit(@PathVariable Long id, @RequestBody List<StocktakeDetail> details) {
        stocktakeService.submit(id, details);
        return Result.success("盘点完成");
    }
}
