package com.dtx.fms.controller;

import com.dtx.fms.entity.User;
import com.dtx.fms.response.APIResponse;
import com.dtx.fms.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "User Management", description = "APIs for managing users")
public class UserController {

    private final UserService userService;

    @GetMapping
    @Operation(summary = "Get all users", description = "Retrieve all users in the system")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully")
    })
    public ResponseEntity<APIResponse<List<User>>> getAllUsers() {
        log.debug("REST request to get all users");
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(APIResponse.success("Users retrieved successfully", users));
    }

    @GetMapping("/paginated")
    public ResponseEntity<APIResponse<Page<User>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        log.debug("REST request to get users with pagination: page={}, size={}, sortBy={}, sortDir={}", 
                  page, size, sortBy, sortDir);
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : 
                   Sort.by(sortBy).ascending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<User> users = userService.getAllUsers(pageable);
        
        return ResponseEntity.ok(APIResponse.success("Users retrieved successfully", users));
    }

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<User>> getUserById(@PathVariable Long id) {
        log.debug("REST request to get user by id: {}", id);
        User user = userService.getUserById(id);
        return ResponseEntity.ok(APIResponse.success("User retrieved successfully", user));
    }

    @PostMapping
    public ResponseEntity<APIResponse<User>> createUser(@Valid @RequestBody User user) {
        log.debug("REST request to create user: {}", user.getUsername());
        User createdUser = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(APIResponse.success("User created successfully", createdUser));
    }

    @PutMapping("/{id}")
    public ResponseEntity<APIResponse<User>> updateUser(
            @PathVariable Long id, 
            @Valid @RequestBody User userDetails) {
        log.debug("REST request to update user: {}", id);
        User updatedUser = userService.updateUser(id, userDetails);
        return ResponseEntity.ok(APIResponse.success("User updated successfully", updatedUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<Void>> deleteUser(@PathVariable Long id) {
        log.debug("REST request to delete user: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.ok(APIResponse.success("User deleted successfully", null));
    }

    @GetMapping("/search")
    public ResponseEntity<APIResponse<List<User>>> searchUsers(@RequestParam String q) {
        log.debug("REST request to search users with term: {}", q);
        List<User> users = userService.searchUsers(q);
        return ResponseEntity.ok(APIResponse.success("Users search completed", users));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<APIResponse<List<User>>> getUsersByStatus(@PathVariable User.UserStatus status) {
        log.debug("REST request to get users by status: {}", status);
        List<User> users = userService.getUsersByStatus(status);
        return ResponseEntity.ok(APIResponse.success("Users retrieved by status", users));
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<APIResponse<User>> getUserByUsername(@PathVariable String username) {
        log.debug("REST request to get user by username: {}", username);
        return userService.findByUsername(username)
                .map(user -> ResponseEntity.ok(APIResponse.success("User found", user)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(APIResponse.notFound("User not found with username: " + username)));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<APIResponse<User>> getUserByEmail(@PathVariable String email) {
        log.debug("REST request to get user by email: {}", email);
        return userService.findByEmail(email)
                .map(user -> ResponseEntity.ok(APIResponse.success("User found", user)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(APIResponse.notFound("User not found with email: " + email)));
    }
}
