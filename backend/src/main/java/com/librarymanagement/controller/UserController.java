package com.librarymanagement.controller;

import com.librarymanagement.entity.User;
import com.librarymanagement.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(
            @Valid @RequestBody RegisterUserRequest request) {

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());

        try {
            User registeredUser = userService.registerUser(user);

            // Password ni response lo pampakunda safe user object create chestunnam
            Map<String, Object> safeUser = new LinkedHashMap<>();
            safeUser.put("id", registeredUser.getId());
            safeUser.put("name", registeredUser.getName());
            safeUser.put("email", registeredUser.getEmail());
            safeUser.put("role", registeredUser.getRole());

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "User registered successfully");
            response.put("user", safeUser);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);

        } catch (DataIntegrityViolationException exception) {

            Map<String, String> response = new LinkedHashMap<>();
            response.put(
                    "error",
                    "A user with this email already exists"
            );

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(response);
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException exception) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        for (FieldError fieldError :
                exception.getBindingResult().getFieldErrors()) {

            fieldErrors.put(
                    fieldError.getField(),
                    fieldError.getDefaultMessage()
            );
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("error", "Validation failed");
        response.put("fields", fieldErrors);

        return ResponseEntity
                .badRequest()
                .body(response);
    }

    public static class RegisterUserRequest {

        @NotBlank(message = "Name is required")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(
                min = 6,
                message = "Password must contain at least 6 characters"
        )
        private String password;

        @NotBlank(message = "Role is required")
        private String role;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }
    }
}