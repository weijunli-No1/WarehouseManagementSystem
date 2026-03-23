package com.warehouse.controller;

import com.warehouse.common.result.Result;
import com.warehouse.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogService logService;

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) String module,
                          @RequestParam(required = false) String keyword) {
        return Result.success(logService.page(current, size, module, keyword));
    }
}
