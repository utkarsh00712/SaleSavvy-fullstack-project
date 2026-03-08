package com.example.App.UserRepositiories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.App.Entities.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

	List<Product> findByCategory_CategoryId(Integer categoryId);

	String findCategoryNameByProductId(int productId);

	
}
