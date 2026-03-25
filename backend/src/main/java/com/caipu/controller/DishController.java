package com.caipu.controller;

import com.caipu.common.Result;
import com.caipu.entity.Dish;
import com.caipu.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;

    /** 前台获取菜品（支持按分类和关键字搜索） */
    @GetMapping("/api/dishes")
    public Result<List<Dish>> listPublic(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        if (keyword != null && !keyword.isBlank()) {
            return Result.success(dishService.search(keyword));
        }
        if (categoryId != null) {
            return Result.success(dishService.findByCategory(categoryId));
        }
        return Result.success(dishService.findAvailable());
    }

    /** 前台获取菜品详情 */
    @GetMapping("/api/dishes/{id}")
    public Result<Dish> detailPublic(@PathVariable Long id) {
        return Result.success(dishService.findById(id));
    }

    /** 后台获取所有菜品列表 */
    @GetMapping("/api/admin/dishes")
    public Result<List<Dish>> list() {
        return Result.success(dishService.findAll());
    }

    /** 后台获取菜品详情 */
    @GetMapping("/api/admin/dishes/{id}")
    public Result<Dish> detail(@PathVariable Long id) {
        return Result.success(dishService.findById(id));
    }

    /** 后台新增菜品 */
    @PostMapping("/api/admin/dishes")
    public Result<Dish> create(@RequestBody Dish dish) {
        return Result.success(dishService.save(dish));
    }

    /** 后台更新菜品 */
    @PutMapping("/api/admin/dishes/{id}")
    public Result<Dish> update(@PathVariable Long id, @RequestBody Dish dish) {
        return Result.success(dishService.update(id, dish));
    }

    /** 后台删除菜品 */
    @DeleteMapping("/api/admin/dishes/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dishService.delete(id);
        return Result.success();
    }
}
