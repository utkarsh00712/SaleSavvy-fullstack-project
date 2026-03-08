package com.example.App.UserServiceImplementations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.App.Entities.Cart_Items;
import com.example.App.Entities.Order;
import com.example.App.Entities.OrderItem;
import com.example.App.Entities.OrderStatus;
import com.example.App.UserRepositiories.CartRepository;
import com.example.App.UserRepositiories.OrderItemRepository;
import com.example.App.UserRepositiories.OrderRepository;
import com.example.App.UserServices.PaymentServiceContract;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Service
public class PaymentService implements PaymentServiceContract {
	
	private final OrderRepository orderRepository;
	private final OrderItemRepository orderItemRepository;
	private final CartRepository cartRepository;
	
	

	public PaymentService(OrderRepository orderRepository, OrderItemRepository orderItemRepository,
			CartRepository cartRepository) {
		super();
		this.orderRepository = orderRepository;
		this.orderItemRepository = orderItemRepository;
		this.cartRepository = cartRepository;
	}
	
	@Value("${razorpay.key_id}")
	private String razorpayKeyId;

	@Value("${razorpay.key_secret}")
	private String razorpayKeySecret;
	

	@Override
	public String createOrder(int userId, BigDecimal totalAmount, List<OrderItem> cartItems) throws RazorpayException {
		
		// Create razorpay Client
		
		RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
		
		// Preparing Razorpay Order Request\
		var orderRequest = new JSONObject();
		orderRequest.put("amount", totalAmount.multiply(BigDecimal.valueOf(100)).intValue());
		orderRequest.put("currency", "INR");
		orderRequest.put("receipt", "txn_"+System.currentTimeMillis());
		
		// Create RazorPay order
		
		com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);
		
		// Save Order Details in Database
		Order order = new Order();
		order.setOrderId(razorpayOrder.get("id"));
		order.setUserId(userId);
		order.setTotalAmount(totalAmount);
		order.setStatus(OrderStatus.PENDING);
		order.setCreatedAt(LocalDateTime.now());
		orderRepository.save(order);
		
		return razorpayOrder.get("id");
		
	}


	@Override
	public boolean verifyPayment(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature,
			int userId) {
		try {
			// Prepare Signature Vlaidation Attributes
			
			JSONObject attributes = new JSONObject();
			attributes.put("razorpay_order_id", razorpayOrderId);
			attributes.put("razorpay_payment_id", razorpayPaymentId);
			attributes.put("razorpay_signature", razorpaySignature);
			
			//Verify razorPay Signature
			boolean isSignatureValid = com.razorpay.Utils.verifyPaymentSignature(attributes, razorpayKeySecret);
			
			if(isSignatureValid) {
				//Update Order Status to Success
				Order order = orderRepository.findById(razorpayOrderId)
						.orElseThrow(()-> new RuntimeException("Order Not Found"));
				order.setStatus(OrderStatus.SUCCESS);
				order.setUpadtedAt(LocalDateTime.now());
				orderRepository.save(order);
				
				// Fetch Cart items For User
				List<Cart_Items> cartItems = cartRepository.findCartItemsWithProductDetails(userId);
				
				// Saver Order Items
				for(Cart_Items cartItem: cartItems) {
					OrderItem orderItem = new OrderItem();
					orderItem.setOrder(order);
					orderItem.setProductId(cartItem.getProduct().getProductId());
					orderItem.setQuantity(cartItem.getQuantity());
					orderItem.setPricePerUnit(cartItem.getProduct().getPrice());
					orderItem.setTotalPrice(cartItem.getProduct().getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
					orderItemRepository.save(orderItem);
				}
				
				// Clear user Cart
				cartRepository.deleteAllCartItemsByUserId(userId);
				return true;
			} else {
				return false;
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		
		
	}
	

}
