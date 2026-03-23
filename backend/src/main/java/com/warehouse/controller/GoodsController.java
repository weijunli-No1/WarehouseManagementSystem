package com.warehouse.controller;

import com.warehouse.common.result.Result;
import com.warehouse.entity.Goods;
import com.warehouse.entity.GoodsCategory;
import com.warehouse.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;

    @GetMapping
    public Result<?> page(@RequestParam(defaultValue = "1") int current,
                          @RequestParam(defaultValue = "10") int size,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) String keyword) {
        return Result.success(goodsService.page(current, size, categoryId, keyword));
    }

    @GetMapping("/all")
    public Result<?> all() {
        return Result.success(goodsService.listAll());
    }

    @PostMapping
    public Result<?> save(@RequestBody Goods goods) {
        goodsService.save(goods);
        return Result.success("添加成功");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Goods goods) {
        goods.setId(id);
        goodsService.update(goods);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        goodsService.delete(id);
        return Result.success("删除成功");
    }

    // 分类
    @GetMapping("/categories")
    public Result<?> categories() {
        return Result.success(goodsService.listCategories());
    }

    @PostMapping("/categories")
    public Result<?> saveCategory(@RequestBody GoodsCategory cat) {
        goodsService.saveCategory(cat);
        return Result.success("添加成功");
    }

    @PutMapping("/categories/{id}")
    public Result<?> updateCategory(@PathVariable Long id, @RequestBody GoodsCategory cat) {
        cat.setId(id);
        goodsService.updateCategory(cat);
        return Result.success("更新成功");
    }

    @DeleteMapping("/categories/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        goodsService.deleteCategory(id);
        return Result.success("删除成功");
    }
}
