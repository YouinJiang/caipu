package com.caipu.service;

import com.caipu.dto.CartItemVO;
import com.caipu.entity.CartItem;
import com.caipu.entity.Dish;
import com.caipu.repository.CartItemRepository;
import com.caipu.repository.DishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final DishRepository dishRepository;

    public List<CartItemVO> findAll() {
        return cartItemRepository.findAll().stream().map(item -> {
            CartItemVO vo = new CartItemVO();
            vo.setId(item.getId());
            vo.setDishId(item.getDishId());
            vo.setQuantity(item.getQuantity());
            vo.setCreatedAt(item.getCreatedAt());
            dishRepository.findById(item.getDishId()).ifPresent(dish -> {
                vo.setDishName(dish.getName());
                vo.setDishImage(dish.getImageUrl());
                vo.setDishPrice(dish.getPrice());
            });
            return vo;
        }).collect(Collectors.toList());
    }

    public CartItem addToCart(Long dishId, Integer quantity) {
        if (!dishRepository.existsById(dishId)) {
            throw new IllegalArgumentException("菜品不存在：" + dishId);
        }
        // 如果已有则增加数量
        return cartItemRepository.findByDishId(dishId).map(existing -> {
            existing.setQuantity(existing.getQuantity() + (quantity == null ? 1 : quantity));
            return cartItemRepository.save(existing);
        }).orElseGet(() -> {
            CartItem item = new CartItem();
            item.setDishId(dishId);
            item.setQuantity(quantity == null ? 1 : quantity);
            return cartItemRepository.save(item);
        });
    }

    public CartItem updateQuantity(Long id, Integer quantity) {
        CartItem item = cartItemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("购物车项不存在：" + id));
        if (quantity <= 0) {
            cartItemRepository.delete(item);
            return null;
        }
        item.setQuantity(quantity);
        return cartItemRepository.save(item);
    }

    public void delete(Long id) {
        cartItemRepository.deleteById(id);
    }

    public void clear() {
        cartItemRepository.deleteAll();
    }
}
