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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoodsService {

    private final GoodsMapper goodsMapper;
    private final GoodsCategoryMapper categoryMapper;
    private final InventoryMapper inventoryMapper;

    public Page<Goods> page(int current, int size, Long categoryId, String keyword) {
        LambdaQueryWrapper<Goods> w = new LambdaQueryWrapper<>();
        if (categoryId != null) w.eq(Goods::getCategoryId, categoryId);
        if (StringUtils.hasText(keyword)) {
            w.and(q -> q.like(Goods::getName, keyword).or().like(Goods::getSku, keyword));
        }
        w.orderByDesc(Goods::getCreateTime);
        Page<Goods> page = goodsMapper.selectPage(new Page<>(current, size), w);

        // 填充分类名和库存
        List<Long> ids = page.getRecords().stream().map(Goods::getId).toList();
        if (!ids.isEmpty()) {
            List<Inventory> invList = inventoryMapper.selectList(
                new LambdaQueryWrapper<Inventory>().in(Inventory::getGoodsId, ids));
            Map<Long, Inventory> invMap = invList.stream()
                .collect(Collectors.toMap(Inventory::getGoodsId, i -> i));

            List<GoodsCategory> cats = categoryMapper.selectList(null);
            Map<Long, String> catMap = cats.stream()
                .collect(Collectors.toMap(GoodsCategory::getId, GoodsCategory::getName));

            page.getRecords().forEach(g -> {
                g.setCategoryName(catMap.get(g.getCategoryId()));
                Inventory inv = invMap.get(g.getId());
                if (inv != null) {
                    g.setQuantity(inv.getQuantity());
                    g.setLocation(inv.getLocation());
                    g.setWarningMin(inv.getWarningMin());
                    g.setWarningMax(inv.getWarningMax());
                }
            });
        }
        return page;
    }

    public List<Goods> listAll() {
        return goodsMapper.selectList(new LambdaQueryWrapper<Goods>()
            .eq(Goods::getStatus, 1).select(Goods::getId, Goods::getName, Goods::getSku, Goods::getUnit));
    }

    @Transactional
    public void save(Goods goods) {
        goodsMapper.insert(goods);
        Inventory inv = new Inventory();
        inv.setGoodsId(goods.getId());
        inv.setQuantity(0);
        inv.setWarningMin(goods.getWarningMin() != null ? goods.getWarningMin() : 10);
        inv.setWarningMax(goods.getWarningMax() != null ? goods.getWarningMax() : 1000);
        inv.setLocation(goods.getLocation());
        inventoryMapper.insert(inv);
    }

    public void update(Goods goods) {
        goodsMapper.updateById(goods);
        if (goods.getWarningMin() != null || goods.getWarningMax() != null || goods.getLocation() != null) {
            Inventory inv = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>().eq(Inventory::getGoodsId, goods.getId()));
            if (inv != null) {
                if (goods.getWarningMin() != null) inv.setWarningMin(goods.getWarningMin());
                if (goods.getWarningMax() != null) inv.setWarningMax(goods.getWarningMax());
                if (goods.getLocation() != null) inv.setLocation(goods.getLocation());
                inventoryMapper.updateById(inv);
            }
        }
    }

    @Transactional
    public void delete(Long id) {
        goodsMapper.deleteById(id);
        inventoryMapper.delete(new LambdaQueryWrapper<Inventory>().eq(Inventory::getGoodsId, id));
    }

    // 分类管理
    public List<GoodsCategory> listCategories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<GoodsCategory>().orderByAsc(GoodsCategory::getSort));
    }

    public void saveCategory(GoodsCategory cat) { categoryMapper.insert(cat); }
    public void updateCategory(GoodsCategory cat) { categoryMapper.updateById(cat); }
    public void deleteCategory(Long id) { categoryMapper.deleteById(id); }
}
