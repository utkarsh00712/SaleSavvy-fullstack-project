package com.example.App.UserRepositiories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.App.Entities.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Integer> {

	List<ProductImage> findByProduct_productId(int productId);
}
