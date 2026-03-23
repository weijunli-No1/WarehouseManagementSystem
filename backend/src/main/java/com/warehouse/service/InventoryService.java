package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.Goods;
import com.warehouse.entity.GoodsCategory;
import com.warehouse.entity.Inventory;
import com.warehouse.mapper.GoodsCategoryMapper;
import com.warehouse.mapper.GoodsMapper;
import com.warehouse.mapper.InventoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;
    private final GoodsMapper goodsMapper;
    private final GoodsCategoryMapper categoryMapper;

    public Page<Inventory> page(int current, int size, String keyword, String alert) {
        // 先查货物
        LambdaQueryWrapper<Goods> gw = new LambdaQueryWrapper<Goods>().eq(Goods::getStatus, 1);
        if (StringUtils.hasText(keyword)) {
            gw.and(q -> q.like(Goods::getName, keyword).or().like(Goods::getSku, keyword));
        }
        List<Goods> goodsList = goodsMapper.selectList(gw);
        if (goodsList.isEmpty()) return new Page<>();

        Map<Long, Goods> goodsMap = goodsList.stream().collect(Collectors.toMap(Goods::getId, g -> g));
        Set<Long> goodsIds = goodsMap.keySet();

        LambdaQueryWrapper<Inventory> iw = new LambdaQueryWrapper<Inventory>()
            .in(Inventory::getGoodsId, goodsIds);
        if ("low".equals(alert)) {
            iw.apply("quantity <= warning_min");
        } else if ("high".equals(alert)) {
            iw.apply("quantity >= warning_max");
        }
        Page<Inventory> page = inventoryMapper.selectPage(new Page<>(current, size), iw);

        // 填充分类名
        List<GoodsCategory> cats = categoryMapper.selectList(null);
        Map<Long, String> catMap = cats.stream().collect(Collectors.toMap(GoodsCategory::getId, GoodsCategory::getName));

        page.getRecords().forEach(inv -> {
            Goods g = goodsMap.get(inv.getGoodsId());
            if (g != null) {
                inv.setGoodsName(g.getName());
                inv.setGoodsSku(g.getSku());
                inv.setGoodsUnit(g.getUnit());
                inv.setCategoryName(catMap.get(g.getCategoryId()));
            }
        });
        return page;
    }

    public List<Inventory> listWarning() {
        return inventoryMapper.selectList(
            new LambdaQueryWrapper<Inventory>().apply("quantity <= warning_min"));
    }

    public Map<String, Object> stats() {
        List<Inventory> all = inventoryMapper.selectList(null);
        long total = all.size();
        long low = all.stream().filter(i -> i.getQuantity() <= i.getWarningMin()).count();
        long high = all.stream().filter(i -> i.getQuantity() >= i.getWarningMax()).count();
        long normal = total - low - high;
        Map<String, Object> m = new HashMap<>();
        m.put("total", total);
        m.put("low", low);
        m.put("high", high);
        m.put("normal", normal);
        return m;
    }

    public void updateWarning(Long goodsId, Integer min, Integer max) {
        Inventory inv = inventoryMapper.selectOne(
            new LambdaQueryWrapper<Inventory>().eq(Inventory::getGoodsId, goodsId));
        if (inv != null) {
            inv.setWarningMin(min);
            inv.setWarningMax(max);
            inventoryMapper.updateById(inv);
        }
    }
}
