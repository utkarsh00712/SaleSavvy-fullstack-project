package com.example.App.UserServices;

import java.util.Map;

import com.example.App.Entities.User;

public interface OrderServiceContract {

	public Map<String, Object> getOrdersForUser(User user);
}
