package com.example.App.userControllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.App.Entities.Product;
import com.example.App.Entities.User;
import com.example.App.UserServices.ProductServiceContract;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/products")
public class ProductController {

	private ProductServiceContract productService;

	public ProductController(ProductServiceContract productService) {
		
		this.productService = productService;
	}

	@GetMapping
	
	public ResponseEntity<Map<String, Object>> getProducts(@RequestParam(required = false) String category,
			HttpServletRequest request) {

		try {
			User authenticateduser = (User) request.getAttribute("authenticateduser");

			if (authenticateduser == null) {
				return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));

			}

			List<Product> products = productService.getProductsByCategory(category);

			// Build the response
			Map<String, Object> response = new HashMap<>();

			// Add user info
			Map<String, String> userInfo = new HashMap<>();

			userInfo.put("name", authenticateduser.getUsername());
			userInfo.put("role", authenticateduser.getRole().name());
			response.put("user", userInfo);

			List<Map<String, Object>> productlist = new ArrayList<>();
			for (Product product : products) {
				Map<String, Object> productDetails = new HashMap<>();
				productDetails.put("product_id", product.getProductId());
				productDetails.put("name", product.getName());
				productDetails.put("description", product.getDescription());
				productDetails.put("price", product.getPrice());
				productDetails.put("stock", product.getStock());

				// fetch poduct images
				List<String> images = productService.getProductImages(product.getProductId());
				productDetails.put("images", images);
				productlist.add(productDetails);

			}
			response.put("products", productlist);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
		}

	}
}
