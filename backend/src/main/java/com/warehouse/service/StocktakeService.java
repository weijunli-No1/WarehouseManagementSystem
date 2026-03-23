package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.exception.BizException;
import com.warehouse.common.util.OrderNoUtil;
import com.warehouse.entity.*;
import com.warehouse.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StocktakeService {

    private final StocktakeMapper stocktakeMapper;
    private final StocktakeDetailMapper detailMapper;
    private final InventoryMapper inventoryMapper;
    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;

    public Page<Stocktake> page(int current, int size) {
        Page<Stocktake> page = stocktakeMapper.selectPage(
            new Page<>(current, size),
            new LambdaQueryWrapper<Stocktake>().orderByDesc(Stocktake::getCreateTime));
        page.getRecords().forEach(t -> {
            if (t.getOperatorId() != null) {
                var u = userMapper.selectById(t.getOperatorId());
                if (u != null) t.setOperatorName(u.getRealName());
            }
        });
        return page;
    }

    @Transactional
    public Stocktake create(Long operatorId) {
        Stocktake task = new Stocktake();
        task.setTaskNo(OrderNoUtil.generate("ST"));
        task.setStatus("IN_PROGRESS");
        task.setOperatorId(operatorId);
        stocktakeMapper.insert(task);

        // 快照当前库存
        List<Inventory> invList = inventoryMapper.selectList(null);
        Map<Long, Goods> goodsMap = goodsMapper.selectList(null).stream()
            .collect(Collectors.toMap(Goods::getId, g -> g));

        invList.forEach(inv -> {
            StocktakeDetail d = new StocktakeDetail();
            d.setTaskId(task.getId());
            d.setGoodsId(inv.getGoodsId());
            d.setSystemQty(inv.getQuantity());
            detailMapper.insert(d);
        });
        task.setDetails(getDetails(task.getId()));
        return task;
    }

    public List<StocktakeDetail> getDetails(Long taskId) {
        List<StocktakeDetail> list = detailMapper.selectList(
            new LambdaQueryWrapper<StocktakeDetail>().eq(StocktakeDetail::getTaskId, taskId));
        list.forEach(d -> {
            var g = goodsMapper.selectById(d.getGoodsId());
            if (g != null) { d.setGoodsName(g.getName()); d.setGoodsSku(g.getSku()); d.setGoodsUnit(g.getUnit()); }
        });
        return list;
    }

    @Transactional
    public void submit(Long taskId, List<StocktakeDetail> details) {
        Stocktake task = stocktakeMapper.selectById(taskId);
        if (task == null || !"IN_PROGRESS".equals(task.getStatus())) throw new BizException("盘点任务状态异常");

        details.forEach(d -> {
            if (d.getActualQty() == null) d.setActualQty(d.getSystemQty());
            d.setDiffQty(d.getActualQty() - d.getSystemQty());
            detailMapper.updateById(d);
            // 更新库存为实际数量
            Inventory inv = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getGoodsId, d.getGoodsId()));
            if (inv != null) {
                inv.setQuantity(d.getActualQty());
                inventoryMapper.updateById(inv);
            }
        });
        task.setStatus("FINISHED");
        task.setFinishTime(LocalDateTime.now());
        stocktakeMapper.updateById(task);
    }
}
