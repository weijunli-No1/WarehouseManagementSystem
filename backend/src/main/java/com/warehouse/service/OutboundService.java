package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.exception.BizException;
import com.warehouse.common.util.OrderNoUtil;
import com.warehouse.entity.Inventory;
import com.warehouse.entity.OutboundOrder;
import com.warehouse.mapper.GoodsMapper;
import com.warehouse.mapper.InventoryMapper;
import com.warehouse.mapper.OutboundOrderMapper;
import com.warehouse.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OutboundService {

    private final OutboundOrderMapper outboundMapper;
    private final InventoryMapper inventoryMapper;
    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;

    public Page<OutboundOrder> page(int current, int size, String status, String keyword) {
        LambdaQueryWrapper<OutboundOrder> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) w.eq(OutboundOrder::getStatus, status);
        if (StringUtils.hasText(keyword)) w.like(OutboundOrder::getOrderNo, keyword);
        w.orderByDesc(OutboundOrder::getCreateTime);
        Page<OutboundOrder> page = outboundMapper.selectPage(new Page<>(current, size), w);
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
        return page;
    }

    public void create(OutboundOrder order, Long operatorId) {
        order.setOrderNo(OrderNoUtil.generate("OUT"));
        order.setOperatorId(operatorId);
        order.setStatus("PENDING");
        outboundMapper.insert(order);
    }

    @Transactional
    public void approve(Long id, boolean approved, Long approverId) {
        OutboundOrder order = outboundMapper.selectById(id);
        if (order == null || !"PENDING".equals(order.getStatus())) {
            throw new BizException("单据不存在或已处理");
        }
        if (approved) {
            Inventory inv = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getGoodsId, order.getGoodsId()));
            if (inv == null || inv.getQuantity() < order.getQuantity()) {
                throw new BizException("库存不足，无法出库");
            }
            inv.setQuantity(inv.getQuantity() - order.getQuantity());
            inventoryMapper.updateById(inv);
        }
        order.setStatus(approved ? "APPROVED" : "REJECTED");
        order.setApproverId(approverId);
        order.setApproveTime(LocalDateTime.now());
        outboundMapper.updateById(order);
    }

    public void delete(Long id) {
        OutboundOrder o = outboundMapper.selectById(id);
        if (o != null && "APPROVED".equals(o.getStatus())) throw new BizException("已审批单据不可删除");
        outboundMapper.deleteById(id);
    }
}
