package com.dtx.fms.service;

import com.dtx.fms.entity.User;
import com.dtx.fms.exception.BadRequestException;
import com.dtx.fms.exception.ResourceNotFoundException;
import com.dtx.fms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.debug("Fetching all users");
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<User> getAllUsers(Pageable pageable) {
        log.debug("Fetching users with pagination: {}", pageable);
        return userRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        log.debug("Fetching user by id: {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        log.debug("Finding user by username: {}", username);
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        log.debug("Finding user by email: {}", email);
        return userRepository.findByEmail(email);
    }

    public User createUser(User user) {
        log.debug("Creating new user: {}", user.getUsername());
        
        // Validate unique constraints
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new BadRequestException("Username already exists: " + user.getUsername());
        }
        
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new BadRequestException("Email already exists: " + user.getEmail());
        }
        
        // Set default status if not provided
        if (user.getStatus() == null) {
            user.setStatus(User.UserStatus.ACTIVE);
        }
        
        User savedUser = userRepository.save(user);
        log.info("Created user with id: {}", savedUser.getId());
        return savedUser;
    }

    public User updateUser(Long id, User userDetails) {
        log.debug("Updating user with id: {}", id);
        
        User existingUser = getUserById(id);
        
        // Check if username is being changed and if it's already taken
        if (!existingUser.getUsername().equals(userDetails.getUsername()) && 
            userRepository.existsByUsername(userDetails.getUsername())) {
            throw new BadRequestException("Username already exists: " + userDetails.getUsername());
        }
        
        // Check if email is being changed and if it's already taken
        if (!existingUser.getEmail().equals(userDetails.getEmail()) && 
            userRepository.existsByEmail(userDetails.getEmail())) {
            throw new BadRequestException("Email already exists: " + userDetails.getEmail());
        }
        
        // Update fields
        existingUser.setUsername(userDetails.getUsername());
        existingUser.setEmail(userDetails.getEmail());
        existingUser.setFirstName(userDetails.getFirstName());
        existingUser.setLastName(userDetails.getLastName());
        existingUser.setPhone(userDetails.getPhone());
        existingUser.setStatus(userDetails.getStatus());
        
        // Password update should be handled separately with encryption
        if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
            existingUser.setPassword(userDetails.getPassword());
        }
        
        User updatedUser = userRepository.save(existingUser);
        log.info("Updated user with id: {}", updatedUser.getId());
        return updatedUser;
    }

    public void deleteUser(Long id) {
        log.debug("Deleting user with id: {}", id);
        
        User user = getUserById(id);
        userRepository.delete(user);
        
        log.info("Deleted user with id: {}", id);
    }

    @Transactional(readOnly = true)
    public List<User> searchUsers(String search) {
        log.debug("Searching users with term: {}", search);
        return userRepository.searchUsers(search);
    }

    @Transactional(readOnly = true)
    public List<User> getUsersByStatus(User.UserStatus status) {
        log.debug("Fetching users by status: {}", status);
        return userRepository.findByStatus(status);
    }
}
