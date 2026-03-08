package com.example.App.AdminServiceContract;

import com.example.App.Entities.User;

public interface AdminUserServiceContract {
	public User modifyUser(Integer userId, String username, String email, String role);
	public User getUserById(Integer userId);
}
