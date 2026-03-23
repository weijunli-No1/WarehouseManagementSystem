package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.exception.BizException;
import com.warehouse.common.util.OrderNoUtil;
import com.warehouse.entity.InboundOrder;
import com.warehouse.entity.Inventory;
import com.warehouse.mapper.GoodsMapper;
import com.warehouse.mapper.InboundOrderMapper;
import com.warehouse.mapper.InventoryMapper;
import com.warehouse.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InboundService {

    private final InboundOrderMapper inboundMapper;
    private final InventoryMapper inventoryMapper;
    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;

    public Page<InboundOrder> page(int current, int size, String status, String keyword) {
        LambdaQueryWrapper<InboundOrder> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) w.eq(InboundOrder::getStatus, status);
        if (StringUtils.hasText(keyword)) w.like(InboundOrder::getOrderNo, keyword);
        w.orderByDesc(InboundOrder::getCreateTime);
        Page<InboundOrder> page = inboundMapper.selectPage(new Page<>(current, size), w);
        fillNames(page);
        return page;
    }

    private void fillNames(Page<InboundOrder> page) {
        page.getRecords().forEach(o -> {
            var g = goodsMapper.selectById(o.getGoodsId());
            if (g != null) { o.setGoodsName(g.getName()); o.setGoodsSku(g.getSku()); }
            if (o.getOperatorId() != null) {
                var u = userMapper.selectById(o.getOperatorId());
                if (u != null) o.setOperatorName(u.getRealName());
            }
            if (o.getApproverId() != null) {
                var u = userMapper.selectById(o.getApproverId());
                if (u != null) o.setApproverName(u.getRealName());
            }
        });
    }

    public void create(InboundOrder order, Long operatorId) {
        order.setOrderNo(OrderNoUtil.generate("IN"));
        order.setOperatorId(operatorId);
        order.setStatus("PENDING");
        inboundMapper.insert(order);
    }

    @Transactional
    public void approve(Long id, boolean approved, Long approverId) {
        InboundOrder order = inboundMapper.selectById(id);
        if (order == null || !"PENDING".equals(order.getStatus())) {
            throw new BizException("单据不存在或已处理");
        }
        order.setStatus(approved ? "APPROVED" : "REJECTED");
        order.setApproverId(approverId);
        order.setApproveTime(LocalDateTime.now());
        inboundMapper.updateById(order);

        if (approved) {
            Inventory inv = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getGoodsId, order.getGoodsId()));
            if (inv == null) {
                inv = new Inventory();
                inv.setGoodsId(order.getGoodsId());
                inv.setQuantity(order.getQuantity());
                inv.setWarningMin(10);
                inv.setWarningMax(1000);
                inventoryMapper.insert(inv);
            } else {
                inv.setQuantity(inv.getQuantity() + order.getQuantity());
                inventoryMapper.updateById(inv);
            }
        }
    }

    public void delete(Long id) {
        InboundOrder o = inboundMapper.selectById(id);
        if (o != null && "APPROVED".equals(o.getStatus())) throw new BizException("已审批单据不可删除");
        inboundMapper.deleteById(id);
    }
}
