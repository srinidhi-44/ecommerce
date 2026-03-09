package com.example.ecommerce.repository;

import com.example.ecommerce.model.RatingReview;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RatingReviewRepository extends JpaRepository<RatingReview, Long> {
    List<RatingReview> findByProduct(Product product);
    
    List<RatingReview> findByCustomer(Customer customer);
    
    RatingReview findByProductAndCustomer(Product product, Customer customer);
    
    @Query("SELECT AVG(r.rating) FROM RatingReview r WHERE r.product.id = :productId")
    Double getAverageRatingByProductId(@Param("productId") Long productId);
}