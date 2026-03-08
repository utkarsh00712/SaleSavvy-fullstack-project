package com.example.App.UserServices;

import java.util.List;

import com.example.App.Entities.Product;

public interface ProductServiceContract {

	public List<Product> getProductsByCategory(String categoryName);
	
	public List<String> getProductImages(Integer productId);
}
