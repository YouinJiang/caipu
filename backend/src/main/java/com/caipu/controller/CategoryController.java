package com.caipu.controller;

import com.caipu.common.Result;
import com.caipu.entity.Category;
import com.caipu.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /** 前台获取分类列表 */
    @GetMapping("/api/categories")
    public Result<List<Category>> listPublic() {
        return Result.success(categoryService.findAll());
    }

    /** 后台获取分类列表 */
    @GetMapping("/api/admin/categories")
    public Result<List<Category>> list() {
        return Result.success(categoryService.findAll());
    }

    /** 后台新增分类 */
    @PostMapping("/api/admin/categories")
    public Result<Category> create(@RequestBody Category category) {
        return Result.success(categoryService.save(category));
    }

    /** 后台更新分类 */
    @PutMapping("/api/admin/categories/{id}")
    public Result<Category> update(@PathVariable Long id, @RequestBody Category category) {
        return Result.success(categoryService.update(id, category));
    }

    /** 后台删除分类 */
    @DeleteMapping("/api/admin/categories/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
