package com.example.App.userControllers;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.App.Entities.User;
import com.example.App.UserServices.OrderServiceContract;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderServiceContract orderService;

    public OrderController(OrderServiceContract orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getOrdersForUser(HttpServletRequest request) {

        try {

            // ✅ USE SAME ATTRIBUTE NAME AS YOUR FILTER
            User authenticatedUser =
                    (User) request.getAttribute("authenticateduser");

            // ✅ VERY IMPORTANT NULL CHECK
            if (authenticatedUser == null) {
                return ResponseEntity.status(401)
                        .body(Map.of("error", "User not authenticated"));
            }

            Map<String, Object> response =
                    orderService.getOrdersForUser(authenticatedUser);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(Map.of("error", "Failed to fetch orders"));
        }
    }
}