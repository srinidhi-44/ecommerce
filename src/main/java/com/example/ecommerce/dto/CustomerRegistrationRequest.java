package com.example.ecommerce.dto;

import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.User;

public class CustomerRegistrationRequest {

    private User user;
    private Customer customer;

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
}
