package com.caipu.repository;

import com.caipu.entity.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DishRepository extends JpaRepository<Dish, Long> {
    List<Dish> findByCategoryIdAndIsAvailableTrue(Long categoryId);
    List<Dish> findByIsAvailableTrue();
    List<Dish> findByNameContainingAndIsAvailableTrue(String name);
    List<Dish> findAllByOrderByCreatedAtDesc();
}
