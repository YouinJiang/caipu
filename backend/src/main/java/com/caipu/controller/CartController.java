package com.caipu.controller;

import com.caipu.common.Result;
import com.caipu.dto.AddCartRequest;
import com.caipu.dto.CartItemVO;
import com.caipu.entity.CartItem;
import com.caipu.service.CartService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /** 获取购物车列表（所有人共享） */
    @GetMapping
    public Result<List<CartItemVO>> list() {
        return Result.success(cartService.findAll());
    }

    /** 加入购物车 */
    @PostMapping
    public Result<CartItem> add(@RequestBody AddCartRequest request) {
        return Result.success(cartService.addToCart(request.getDishId(), request.getQuantity()));
    }

    /** 修改购物车数量 */
    @PutMapping("/{id}")
    public Result<CartItem> update(@PathVariable Long id, @RequestBody UpdateQuantityRequest req) {
        CartItem item = cartService.updateQuantity(id, req.getQuantity());
        return Result.success(item);
    }

    /** 删除购物车单项 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cartService.delete(id);
        return Result.success();
    }

    /** 清空购物车 */
    @DeleteMapping("/clear")
    public Result<Void> clear() {
        cartService.clear();
        return Result.success();
    }

    @Data
    static class UpdateQuantityRequest {
        private Integer quantity;
    }
}
