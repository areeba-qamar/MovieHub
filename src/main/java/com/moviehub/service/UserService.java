package com.moviehub.service;

import com.moviehub.entity.UserEntity;
import com.moviehub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /** REGISTER → only DB + password encode **/
    public UserEntity registerUser(UserEntity user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }


     /** GET USER **/
    public Optional<UserEntity> getUserByEmail(String email) {
        return userRepository.findByEmail(email); // now returns Optional
    }


    /** PASSWORD MATCH **/
    public boolean matchPassword(String raw, String encoded)
    {
        return passwordEncoder.matches(raw, encoded);
    }

    /** GET ALL USERS → Admin only **/
    public List<UserEntity> getAllUsers() {
        UserEntity currentUser = getLoggedInUser();
        if (currentUser.getRole() != UserEntity.Role.ADMIN) {
            throw new RuntimeException("Access Denied: Admins only");
        }
        return userRepository.findAll();
    }

    /** DELETE USER BY ID → Admin only **/
    public String deleteUserById(Long id) {
        UserEntity currentUser = getLoggedInUser();
        if (currentUser.getRole() != UserEntity.Role.ADMIN) {
            throw new RuntimeException("Access Denied: Admins only");
        }
        userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        userRepository.deleteById(id);
        return "User deleted successfully";
    }

    /** GET MY PROFILE → Logged-in user **/
    public UserEntity getMyProfile() {
        return getLoggedInUser();
    }

    /** HELPER: GET CURRENT LOGGED-IN USER **/
    private UserEntity getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }



}
