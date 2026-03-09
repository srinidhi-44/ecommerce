package com.example.ecommerce.config;

import com.example.ecommerce.model.Category;
import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CategoryRepository;
import com.example.ecommerce.repository.CustomerRepository;
import com.example.ecommerce.repository.ProductRepository;
import com.example.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Initializes the database with default users if no users exist.
 * This is a safer and more robust alternative to using data.sql.
 */
// @Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Only initialize data if the user table is empty
        if (userRepository.count() == 0) {
            System.out.println("No users found. Initializing sample data...");

            // 1. Create Categories
            Category electronics = new Category();
            electronics.setName("Electronics");
            electronics.setDescription("Electronic devices and accessories");

            Category books = new Category();
            books.setName("Books");
            books.setDescription("Printed and electronic books");

            Category clothing = new Category();
            clothing.setName("Clothing");
            clothing.setDescription("Apparel and fashion accessories");

            List<Category> savedCategories = categoryRepository.saveAll(Arrays.asList(electronics, books, clothing));
            Category savedElectronics = savedCategories.get(0);
            Category savedBooks = savedCategories.get(1);
            Category savedClothing = savedCategories.get(2);

            // 2. Create Products
            Product laptop = new Product();
            laptop.setName("Laptop");
            laptop.setDescription("High-performance laptop for professionals");
            laptop.setPrice(1200.00);
            laptop.setStock(50);
            laptop.setCategory(savedElectronics);
            laptop.setActive(true);

            Product smartphone = new Product();
            smartphone.setName("Smartphone");
            smartphone.setDescription("Latest generation smartphone with advanced features");
            smartphone.setPrice(800.00);
            smartphone.setStock(100);
            smartphone.setCategory(savedElectronics);
            smartphone.setActive(true);

            Product novel = new Product();
            novel.setName("Novel");
            novel.setDescription("Bestselling science fiction novel");
            novel.setPrice(15.00);
            novel.setStock(200);
            novel.setCategory(savedBooks);
            novel.setActive(true);

            Product tShirt = new Product();
            tShirt.setName("T-Shirt");
            tShirt.setDescription("Comfortable cotton t-shirt");
            tShirt.setPrice(25.00);
            tShirt.setStock(300);
            tShirt.setCategory(savedClothing);
            tShirt.setActive(true);

            productRepository.saveAll(Arrays.asList(laptop, smartphone, novel, tShirt));

            // 3. Create Users
            User johnDoe = new User();
            johnDoe.setUsername("john_doe");
            johnDoe.setPassword(passwordEncoder.encode("password123"));
            johnDoe.setRole("ROLE_USER");
            johnDoe.setEmail("john.doe@example.com");

            User janeSmith = new User();
            janeSmith.setUsername("jane_smith");
            janeSmith.setPassword(passwordEncoder.encode("password456"));
            janeSmith.setRole("ROLE_USER");
            janeSmith.setEmail("jane.smith@example.com");
            
            List<User> savedUsers = userRepository.saveAll(List.of(johnDoe, janeSmith));
            User savedJohnDoe = savedUsers.get(0);
            User savedJaneSmith = savedUsers.get(1);

            // 4. Create Customers
            Customer customerJohn = new Customer();
            customerJohn.setUser(savedJohnDoe);
            customerJohn.setFirstName("John");
            customerJohn.setLastName("Doe");
            customerJohn.setEmail("john.doe@example.com");
            customerJohn.setPhone("123-456-7890");
            customerJohn.setActive(true);

            Customer customerJane = new Customer();
            customerJane.setUser(savedJaneSmith);
            customerJane.setFirstName("Jane");
            customerJane.setLastName("Smith");
            customerJane.setEmail("jane.smith@example.com");
            customerJane.setPhone("098-765-4321");
            customerJane.setActive(true);

            customerRepository.saveAll(Arrays.asList(customerJohn, customerJane));

            System.out.println("Sample data (Users, Categories, Products, Customers) initialized successfully.");
        } else {
            System.out.println("Database already contains users. Skipping data initialization.");
        }
    }
}