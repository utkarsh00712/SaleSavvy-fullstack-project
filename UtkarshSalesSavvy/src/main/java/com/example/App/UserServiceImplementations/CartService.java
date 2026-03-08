package com.example.App.UserServiceImplementations;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.App.Entities.Cart_Items;
import com.example.App.Entities.Product;
import com.example.App.Entities.ProductImage;
import com.example.App.Entities.User;
import com.example.App.UserRepositiories.CartRepository;
import com.example.App.UserRepositiories.ProductImageRepository;
import com.example.App.UserRepositiories.ProductRepository;
import com.example.App.UserRepositiories.UserRepository;
import com.example.App.UserServices.CartServiceContract;
@Service
public class CartService implements CartServiceContract {

	ProductRepository productRepository;

	CartRepository cartRepository;
	
	ProductImageRepository productImageRepository;
     
	UserRepository userRepository;

	

	public CartService(ProductRepository productRepository, CartRepository cartRepository,
			ProductImageRepository productImageRepository, UserRepository userRepository) {
		super();
		this.productRepository = productRepository;
		this.cartRepository = cartRepository;
		this.productImageRepository = productImageRepository;
		this.userRepository = userRepository;
	}

	public void addToCart(User user, int productid, int quantity) {

		Product product = productRepository.findById(productid)
				.orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productid));
		// Fetch cart item for this userld and productid
		Optional<Cart_Items> existingItem = cartRepository.findByUserAndProduct(user.getUserId(), productid);
		if (existingItem.isPresent()) {
			Cart_Items cartItem = existingItem.get();
			cartItem.setQuantity(cartItem.getQuantity() + quantity);
			cartRepository.save(cartItem);
		} else {
			Cart_Items newItem = new Cart_Items(user, product, quantity);
			cartRepository.save(newItem);
		}
	}

	@Override
	public Map<String, Object> getCartItems(User authenticatedUser) {
		List<Cart_Items> cartItems = cartRepository.findCartItemsWithProductDetails(authenticatedUser.getUserId());
		
		Map<String, Object> response = new HashMap<>();
		response.put("username", authenticatedUser.getUsername());
		response.put("role", authenticatedUser.getRole().toString());
		
		List<Map<String, Object>> products = new ArrayList<>();
		
		int overallTotalPrice = 0;
		
		for(Cart_Items cartItem : cartItems) {
			Map<String, Object> productDetails = new HashMap<>();
			
			Product product = cartItem.getProduct();
			List<ProductImage> productImages = productImageRepository.findByProduct_productId(product.getProductId());
//			
//			String imageurl;
//			
//			if(productImages!=null && !productImages.isEmpty()) {
//				imageurl=productImages.get(0).getImageUrl();
//			} else {
//				imageurl = "default_image_url";
//			}
			
			String imageurl = (productImages != null && !productImages.isEmpty())?productImages.get(0).getImageUrl():"default_image_url";
			
			productDetails.put("product_id", product.getProductId());
			productDetails.put("image_url", imageurl);
			productDetails.put("name", product.getName());
			productDetails.put("description", product.getDescription());
			productDetails.put("price_per_unit", product.getPrice());
			productDetails.put("quantity", cartItem.getQuantity());
			productDetails.put("total_price", cartItem.getQuantity()*product.getPrice().doubleValue());
			
			products.add(productDetails);
			
			overallTotalPrice += cartItem.getQuantity()*product.getPrice().doubleValue(); 
		}
		
		Map<String, Object> cart = new HashMap<>();
		cart.put("products", products);
		cart.put("overall_total_price", overallTotalPrice);
		
		response.put("cart", cart);
		return response;
	}

	@Override
	public void updateCartItemQuantity(User authenticateduser, int productId, int quantity) {
		
		User ref = userRepository.findById(authenticateduser.getUserId()).orElseThrow(()-> new RuntimeException("UserNotFound"));
		
		Product product = productRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product Not Found"));
		
	   Optional<Cart_Items> existingItem	= cartRepository.findByUserAndProduct(authenticateduser.getUserId(), productId);
	   
	   if(existingItem.isPresent()) {
		  
		   Cart_Items item = existingItem.get();
		   
		   if(quantity==0) {
			   deleteCartItem(authenticateduser.getUserId(), productId);
		   }else {
			   item.setQuantity(quantity);
			   cartRepository.save(item);
		   }
	   }else {
		 
		   throw new RuntimeException("Cart Item Not Found Associated with product and user");
	   }
	}

	@Override
	public void deleteCartItem(int userId, int productId) {
		
		Product product = productRepository.findById(productId).orElseThrow(()-> new IllegalArgumentException("Product Not Found"));
		cartRepository.deleteCartitem(userId, productId);
	}

	@Override
	public int getCartItemCount(int userId) {
		int count = cartRepository.countTotalItems(userId);
		return count;
	}


	
}
