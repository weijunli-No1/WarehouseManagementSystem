package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.OperationLog;
import com.warehouse.mapper.OperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class LogService {

    private final OperationLogMapper logMapper;

    @Async
    public void log(Long userId, String username, String module, String action, String detail, String ip) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setModule(module);
        log.setAction(action);
        log.setDetail(detail);
        log.setIp(ip);
        logMapper.insert(log);
    }

    public Page<OperationLog> page(int current, int size, String module, String keyword) {
        LambdaQueryWrapper<OperationLog> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(module)) w.eq(OperationLog::getModule, module);
        if (StringUtils.hasText(keyword)) {
            w.and(q -> q.like(OperationLog::getUsername, keyword)
                        .or().like(OperationLog::getAction, keyword));
        }
        w.orderByDesc(OperationLog::getCreateTime);
        return logMapper.selectPage(new Page<>(current, size), w);
    }
}
