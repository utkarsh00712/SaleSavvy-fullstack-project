package com.example.App.UserServices;

import java.util.Map;


import com.example.App.Entities.User;

public interface CartServiceContract {

	public void addToCart(User user, int productId, int quantity);
	
	public Map<String , Object> getCartItems(User authenticatedUser);
	
	public void updateCartItemQuantity(User authenticateduser, int productId, int quantity);
	
	public void deleteCartItem(int userId, int productId);
	
	public int getCartItemCount(int userId);
}
