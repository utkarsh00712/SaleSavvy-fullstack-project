package com.example.App.UserRepositiories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.App.Entities.Cart_Items;

import jakarta.transaction.Transactional;

@Repository
public interface CartRepository extends JpaRepository<Cart_Items, Integer> {

	@Query("SELECT c FROM Cart_Items c WHERE c.user.userId = :userId AND c.product.productId = :productid")
	Optional<Cart_Items> findByUserAndProduct(int userId, int productid);

	 @Query("SELECT c FROM Cart_Items c JOIN FETCH c.product WHERE c.user.userId = :userId")
	    List<Cart_Items> findCartItemsWithProductDetails(
	            @Param("userId") int userId);
	    
	    @Modifying
	    @Transactional
	    @Query("UPDATE Cart_Items c SET c.quantity = :quantity WHERE c.id = :cartitemId")
	    void updateCartItemQuantity(
	            @Param("cartitemId") int cartitemId,
	            @Param("quantity") int quantity);
	    
	    @Modifying
	    @Transactional
	    @Query("DELETE FROM Cart_Items c WHERE c.user.userId = :userId AND c.product.productId = :productId")
	    void deleteCartitem(
	            @Param("userId") int userId,
	            @Param("productId") int productId);
	    
	 // Count the total quantity of items in the cart
	    @Query("SELECT COALESCE(SUM(c.quantity), 0) FROM Cart_Items c WHERE c.user.userId = :userId")
	    int countTotalItems(@Param("userId") int userId);
	    
	    @Modifying
	    @Transactional
	    @Query("DELETE FROM Cart_Items c where c.user.userId = :userId")
	    void deleteAllCartItemsByUserId(int userId);
	   
}
