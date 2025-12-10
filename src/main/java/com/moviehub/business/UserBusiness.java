package com.moviehub.business;

import com.moviehub.dto.LoginRequestDTO;
import com.moviehub.dto.RegisterRequestDTO;
import com.moviehub.entity.UserEntity;
import com.moviehub.service.UserService;
import com.moviehub.config.JWTUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserBusiness {

    @Autowired
    private UserService userService;

    @Autowired
    private JWTUtil jwtUtil;

    /**
     * REGISTER LOGIC
     **/
    public UserEntity register(RegisterRequestDTO request) throws Exception {

        if (userService.getUserByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists with email: " + request.getEmail());
        }

        UserEntity user = new UserEntity();
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

// Assign default role if not provided, and make it uppercase
        String role = request.getRole() != null && !request.getRole().isEmpty()
                ? request.getRole().toUpperCase()
                : "USER";

        user.setRole(UserEntity.Role.valueOf(role));


        return userService.registerUser(user);
    }

    /** LOGIN LOGIC **/

    public String login(LoginRequestDTO request) throws Exception {

        UserEntity user = userService.getUserByEmail(request.getEmail())
                .orElseThrow(() -> new Exception("Invalid email or password"));


        boolean isMatch = userService.matchPassword(request.getPassword(), user.getPassword());
        if (!isMatch) {
            throw new Exception("Invalid email or password");
        }

        // Generate JWT with username + role
        return jwtUtil.generateToken(user.getEmail(), user.getRole());
    }


    // ================= UserBusiness additions =================

    public List<UserEntity> getAllUsers() {
        return userService.getAllUsers();
    }

    public String deleteUserById(Long id) {
        return userService.deleteUserById(id);
    }

    public UserEntity getMyProfile() {
        return userService.getMyProfile();
    }

}




