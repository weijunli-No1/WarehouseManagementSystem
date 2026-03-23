package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.warehouse.entity.*;
import com.warehouse.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final GoodsMapper goodsMapper;
    private final InventoryMapper inventoryMapper;
    private final InboundOrderMapper inboundMapper;
    private final OutboundOrderMapper outboundMapper;
    private final ReplenishmentMapper replenishmentMapper;
    private final UserMapper userMapper;

    public Map<String, Object> summary() {
        long goodsCount = goodsMapper.selectCount(null);
        long userCount = userMapper.selectCount(null);

        List<Inventory> invList = inventoryMapper.selectList(null);
        long lowAlert = invList.stream().filter(i -> i.getQuantity() <= i.getWarningMin()).count();
        long highAlert = invList.stream().filter(i -> i.getQuantity() >= i.getWarningMax()).count();

        long pendingInbound = inboundMapper.selectCount(
            new LambdaQueryWrapper<InboundOrder>().eq(InboundOrder::getStatus, "PENDING"));
        long pendingOutbound = outboundMapper.selectCount(
            new LambdaQueryWrapper<OutboundOrder>().eq(OutboundOrder::getStatus, "PENDING"));
        long pendingReplenish = replenishmentMapper.selectCount(
            new LambdaQueryWrapper<Replenishment>().eq(Replenishment::getStatus, "PENDING"));

        Map<String, Object> m = new HashMap<>();
        m.put("goodsCount", goodsCount);
        m.put("userCount", userCount);
        m.put("lowAlert", lowAlert);
        m.put("highAlert", highAlert);
        m.put("pendingInbound", pendingInbound);
        m.put("pendingOutbound", pendingOutbound);
        m.put("pendingReplenish", pendingReplenish);
        return m;
    }

    public Map<String, Object> trend() {
        // 近7天出入库趋势
        List<String> dates = new ArrayList<>();
        List<Long> inCounts = new ArrayList<>();
        List<Long> outCounts = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.plusDays(1).atStartOfDay();
            dates.add(date.toString());

            long inCount = inboundMapper.selectCount(new LambdaQueryWrapper<InboundOrder>()
                .ge(InboundOrder::getCreateTime, start).lt(InboundOrder::getCreateTime, end));
            long outCount = outboundMapper.selectCount(new LambdaQueryWrapper<OutboundOrder>()
                .ge(OutboundOrder::getCreateTime, start).lt(OutboundOrder::getCreateTime, end));
            inCounts.add(inCount);
            outCounts.add(outCount);
        }

        Map<String, Object> m = new HashMap<>();
        m.put("dates", dates);
        m.put("inCounts", inCounts);
        m.put("outCounts", outCounts);
        return m;
    }

    public List<Map<String, Object>> inventoryTop() {
        List<Inventory> invList = inventoryMapper.selectList(
            new LambdaQueryWrapper<Inventory>().orderByDesc(Inventory::getQuantity).last("LIMIT 10"));
        List<Map<String, Object>> result = new ArrayList<>();
        invList.forEach(inv -> {
            var g = goodsMapper.selectById(inv.getGoodsId());
            if (g != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("name", g.getName());
                item.put("quantity", inv.getQuantity());
                item.put("warningMin", inv.getWarningMin());
                result.add(item);
            }
        });
        return result;
    }
}
