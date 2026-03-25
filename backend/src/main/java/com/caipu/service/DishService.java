package com.caipu.service;

import com.caipu.entity.Dish;
import com.caipu.repository.DishRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DishService {

    private final DishRepository dishRepository;

    public List<Dish> findAll() {
        return dishRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Dish> findAvailable() {
        return dishRepository.findByIsAvailableTrue();
    }

    public List<Dish> findByCategory(Long categoryId) {
        return dishRepository.findByCategoryIdAndIsAvailableTrue(categoryId);
    }

    public List<Dish> search(String keyword) {
        return dishRepository.findByNameContainingAndIsAvailableTrue(keyword);
    }

    public Dish findById(Long id) {
        return dishRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("菜品不存在：" + id));
    }

    public Dish save(Dish dish) {
        if (dish.getName() == null || dish.getName().isBlank()) {
            throw new IllegalArgumentException("菜品名称不能为空");
        }
        return dishRepository.save(dish);
    }

    public Dish update(Long id, Dish dish) {
        Dish existing = findById(id);
        existing.setCategoryId(dish.getCategoryId());
        existing.setName(dish.getName());
        existing.setDescription(dish.getDescription());
        existing.setPrice(dish.getPrice());
        existing.setIngredients(dish.getIngredients());
        existing.setSteps(dish.getSteps());
        existing.setTags(dish.getTags());
        existing.setIsAvailable(dish.getIsAvailable());
        if (dish.getImageUrl() != null && !dish.getImageUrl().isBlank()) {
            existing.setImageUrl(dish.getImageUrl());
        }
        return dishRepository.save(existing);
    }

    public void delete(Long id) {
        dishRepository.deleteById(id);
    }
}
