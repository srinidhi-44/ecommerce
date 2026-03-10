package com.example.ecommerce.service;

import com.example.ecommerce.model.Customer;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CustomerRepository;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.exception.ResourceNotFoundException;
import com.example.ecommerce.exception.DuplicateResourceException;
import com.example.ecommerce.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private UserRepository userRepository;

    public Customer createCustomer(Customer customer) {
        if (customerRepository.findByEmail(customer.getEmail()) != null) {
            throw new DuplicateResourceException("Customer with email '" + customer.getEmail() + "' already exists");
        }
        return customerRepository.save(customer);
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    public Customer getCustomerByEmail(String email) {
        Customer customer = customerRepository.findByEmail(email);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer not found with email: " + email);
        }
        return customer;
    }

    public Customer getCustomerByUser(User user) {
        Customer customer = customerRepository.findByUser(user);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer not found for user: " + user.getUsername());
        }
        return customer;
    }

    public Customer getCustomerByUsername(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
        Customer customer = customerRepository.findByUser(user);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer not found for username: " + username);
        }
        return customer;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = getCustomerById(id);
        
        if (customerDetails.getFirstName() != null) {
            customer.setFirstName(customerDetails.getFirstName());
        }
        if (customerDetails.getLastName() != null) {
            customer.setLastName(customerDetails.getLastName());
        }
        if (customerDetails.getPhone() != null) {
            customer.setPhone(customerDetails.getPhone());
        }
        if (customerDetails.getAddress() != null) {
            customer.setAddress(customerDetails.getAddress());
        }
        if (customerDetails.getCity() != null) {
            customer.setCity(customerDetails.getCity());
        }
        if (customerDetails.getState() != null) {
            customer.setState(customerDetails.getState());
        }
        if (customerDetails.getZipCode() != null) {
            customer.setZipCode(customerDetails.getZipCode());
        }
        if (customerDetails.getCountry() != null) {
            customer.setCountry(customerDetails.getCountry());
        }

        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {
        Customer customer = getCustomerById(id);
        customerRepository.delete(customer);
    }

    

        public void deactivateCustomer(Long id) {

            Customer customer = getCustomerById(id);

            customer.setActive(false);

            customerRepository.save(customer);

        }

    

        public List<UserDto> getAllUsers() {

            return customerRepository.findAll().stream().map(customer -> {

                UserDto userDto = new UserDto();

                userDto.setId(customer.getId());

                userDto.setUsername(customer.getUser().getUsername());

                userDto.setEmail(customer.getUser().getEmail());

                userDto.setFirstName(customer.getFirstName());

                userDto.setLastName(customer.getLastName());

                userDto.setPhone(customer.getPhone());

                userDto.setAddress(customer.getAddress());

                return userDto;

                    }).toList();

                }

            

                public UserDto updateUser(Long id, UserDto userDto) {

                    Customer customer = getCustomerById(id);

                    if (userDto.getFirstName() != null) {

                        customer.setFirstName(userDto.getFirstName());

                    }

                    if (userDto.getLastName() != null) {

                        customer.setLastName(userDto.getLastName());

                    }

                    if (userDto.getPhone() != null) {

                        customer.setPhone(userDto.getPhone());

                    }

                    if (userDto.getAddress() != null) {

                        customer.setAddress(userDto.getAddress());

                    }

            

                    User user = customer.getUser();

                    if (userDto.getUsername() != null) {

                        user.setUsername(userDto.getUsername());

                    }

                    if (userDto.getEmail() != null) {

                        user.setEmail(userDto.getEmail());

                    }

                    userRepository.save(user);

                            customerRepository.save(customer);

                            return userDto;

                        }

                    

                        public void deleteUser(Long id) {

                            Customer customer = getCustomerById(id);

                            User user = customer.getUser();

                            customerRepository.delete(customer);

                            userRepository.delete(user);

                        }

                    }

    