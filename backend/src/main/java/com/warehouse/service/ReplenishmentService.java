package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.exception.BizException;
import com.warehouse.entity.Replenishment;
import com.warehouse.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ReplenishmentService {

    private final ReplenishmentMapper replenishmentMapper;
    private final GoodsMapper goodsMapper;
    private final InventoryMapper inventoryMapper;
    private final UserMapper userMapper;

    public Page<Replenishment> page(int current, int size, String status) {
        LambdaQueryWrapper<Replenishment> w = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) w.eq(Replenishment::getStatus, status);
        w.orderByDesc(Replenishment::getCreateTime);
        Page<Replenishment> page = replenishmentMapper.selectPage(new Page<>(current, size), w);
        page.getRecords().forEach(r -> {
            var g = goodsMapper.selectById(r.getGoodsId());
            if (g != null) { r.setGoodsName(g.getName()); r.setGoodsSku(g.getSku()); }
            var inv = inventoryMapper.selectOne(
                new LambdaQueryWrapper<com.warehouse.entity.Inventory>()
                    .eq(com.warehouse.entity.Inventory::getGoodsId, r.getGoodsId()));
            if (inv != null) r.setCurrentQty(inv.getQuantity());
            if (r.getApplicantId() != null) {
                var u = userMapper.selectById(r.getApplicantId());
                if (u != null) r.setApplicantName(u.getRealName());
            }
            if (r.getApproverId() != null) {
                var u = userMapper.selectById(r.getApproverId());
                if (u != null) r.setApproverName(u.getRealName());
            }
        });
        return page;
    }

    public void create(Replenishment r, Long applicantId) {
        r.setApplicantId(applicantId);
        r.setStatus("PENDING");
        replenishmentMapper.insert(r);
    }

    @Transactional
    public void approve(Long id, boolean approved, Long approverId) {
        Replenishment r = replenishmentMapper.selectById(id);
        if (r == null || !"PENDING".equals(r.getStatus())) throw new BizException("申请不存在或已处理");
        r.setStatus(approved ? "APPROVED" : "REJECTED");
        r.setApproverId(approverId);
        r.setApproveTime(LocalDateTime.now());
        replenishmentMapper.updateById(r);

        if (approved) {
            var inv = inventoryMapper.selectOne(
                new LambdaQueryWrapper<com.warehouse.entity.Inventory>()
                    .eq(com.warehouse.entity.Inventory::getGoodsId, r.getGoodsId()));
            if (inv == null) throw new BizException("该货物无库存记录，无法完成补货");
            inv.setQuantity(inv.getQuantity() + r.getQuantity());
            inventoryMapper.updateById(inv);
        }
    }

    public void delete(Long id) {
        Replenishment r = replenishmentMapper.selectById(id);
        if (r != null && "APPROVED".equals(r.getStatus())) throw new BizException("已批准的补货申请不可删除");
        replenishmentMapper.deleteById(id);
    }
}
