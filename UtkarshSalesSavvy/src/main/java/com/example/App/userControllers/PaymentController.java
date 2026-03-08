package com.example.App.userControllers;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.App.Entities.OrderItem;
import com.example.App.Entities.User;
import com.example.App.UserServices.PaymentServiceContract;
import com.razorpay.RazorpayException;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentServiceContract paymentService;

    @Value("${razorpay.key_id}")
    private String razorpayKeyId;

    public PaymentController(PaymentServiceContract paymentService) {
        this.paymentService = paymentService;
    }

    // ================= CREATE ORDER =================
    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createPaymentOrder(
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request) {

        try {

            User user = (User) request.getAttribute("authenticateduser");
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            }

            BigDecimal totalAmount =
                    new BigDecimal(requestBody.get("totalAmount").toString());

            List<Map<String, Object>> cartItemsRaw =
                    (List<Map<String, Object>>) requestBody.get("cartItems");

            List<OrderItem> cartItems = cartItemsRaw.stream().map(item -> {

                OrderItem orderItem = new OrderItem();

                orderItem.setProductId(
                        Integer.parseInt(item.get("productId").toString())
                );

                orderItem.setQuantity(
                        Integer.parseInt(item.get("quantity").toString())
                );

                BigDecimal pricePerUnit =
                        new BigDecimal(item.get("price").toString());

                orderItem.setPricePerUnit(pricePerUnit);

                orderItem.setTotalPrice(
                        pricePerUnit.multiply(
                                BigDecimal.valueOf(orderItem.getQuantity())
                        )
                );

                return orderItem;

            }).collect(Collectors.toList());

            String razorpayOrderId =
                    paymentService.createOrder(
                            user.getUserId(),
                            totalAmount,
                            cartItems
                    );

            Map<String, Object> response = new HashMap<>();
            response.put("order_id", razorpayOrderId);
            response.put("key", razorpayKeyId);
            response.put("currency", "INR");
            response.put("amount",
                    totalAmount.multiply(BigDecimal.valueOf(100)));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    // ================= VERIFY PAYMENT =================
    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request) {

        try {

            User user = (User) request.getAttribute("authenticateduser");
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body("User not authenticated");
            }

            String razorpayOrderId =
                    (String) requestBody.get("razorpay_order_id");

            String razorpayPaymentId =
                    (String) requestBody.get("razorpay_payment_id");

            String razorpaySignature =
                    (String) requestBody.get("razorpay_signature");

            boolean isVerified =
                    paymentService.verifyPayment(
                            razorpayOrderId,
                            razorpayPaymentId,
                            razorpaySignature,
                            user.getUserId()
                    );

            if (isVerified) {
                return ResponseEntity.ok("Payment verified successfully");
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Payment verification failed");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Verification error");
        }
    }
}
