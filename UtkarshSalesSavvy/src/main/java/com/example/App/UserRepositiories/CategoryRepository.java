package com.example.App.UserRepositiories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.App.Entities.Category;

public interface CategoryRepository  extends JpaRepository<Category, Integer>{
 
	 Optional<Category> findByCategoryName(String categoryName);
}
