package com.example.ecommerce.service;

import com.example.ecommerce.model.RatingReview;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.repository.RatingReviewRepository;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.exception.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RatingReviewService {

    @Autowired
    private RatingReviewRepository ratingReviewRepository;

    @Autowired
    private ProductService productService;

    public RatingReview createReview(RatingReview review) {
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new ValidationException("Rating must be between 1 and 5");
        }
        
        // Check if customer already reviewed this product
        RatingReview existingReview = ratingReviewRepository.findByProductAndCustomer(
            review.getProduct(), review.getCustomer()
        );
        if (existingReview != null) {
            throw new ValidationException("Customer has already reviewed this product");
        }

        RatingReview savedReview = ratingReviewRepository.save(review);
        updateProductRating(review.getProduct().getId());
        return savedReview;
    }

    public RatingReview getReviewById(Long id) {
        return ratingReviewRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + id));
    }

    public List<RatingReview> getReviewsByProduct(Long productId) {
        Product product = productService.getProductById(productId);
        return ratingReviewRepository.findByProduct(product);
    }

    public List<RatingReview> getReviewsByCustomer(Customer customer) {
        return ratingReviewRepository.findByCustomer(customer);
    }

    public RatingReview updateReview(Long id, RatingReview reviewDetails) {
        RatingReview review = getReviewById(id);
        
        if (reviewDetails.getRating() != null) {
            if (reviewDetails.getRating() < 1 || reviewDetails.getRating() > 5) {
                throw new ValidationException("Rating must be between 1 and 5");
            }
            review.setRating(reviewDetails.getRating());
        }
        if (reviewDetails.getTitle() != null) {
            review.setTitle(reviewDetails.getTitle());
        }
        if (reviewDetails.getReviewText() != null) {
            review.setReviewText(reviewDetails.getReviewText());
        }

        RatingReview updatedReview = ratingReviewRepository.save(review);
        updateProductRating(review.getProduct().getId());
        return updatedReview;
    }

    public void deleteReview(Long id) {
        RatingReview review = getReviewById(id);
        Long productId = review.getProduct().getId();
        ratingReviewRepository.delete(review);
        updateProductRating(productId);
    }

    private void updateProductRating(Long productId) {
        Double averageRating = ratingReviewRepository.getAverageRatingByProductId(productId);
        productService.updateAverageRating(productId, averageRating != null ? averageRating : 0.0);
    }
}