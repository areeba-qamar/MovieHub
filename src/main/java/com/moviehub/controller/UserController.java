package com.moviehub.controller;

import com.moviehub.business.UserBusiness;
import com.moviehub.dto.AuthDataDTO;
import com.moviehub.dto.AuthResponseDTO;
import com.moviehub.dto.LoginRequestDTO;
import com.moviehub.dto.RegisterRequestDTO;
import com.moviehub.entity.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserBusiness userBusiness;

    /** REGISTER **/
    @PostMapping("/register")
    public AuthResponseDTO register(@RequestBody RegisterRequestDTO request) throws Exception {

        userBusiness.register(request);

        AuthResponseDTO response = new AuthResponseDTO();
        response.setResponseCode("200");
        response.setResponseDesc("User Registered Successfully");

        return response;
    }

    /** LOGIN **/
    @PostMapping("/login")
    public AuthResponseDTO login(@RequestBody LoginRequestDTO request) throws Exception {

        String token = userBusiness.login(request);

        AuthResponseDTO response = new AuthResponseDTO();
        response.setResponseCode("200");
        response.setResponseDesc("Success");

        AuthDataDTO data = new AuthDataDTO();
        data.setToken(token);
        data.setEmail(request.getEmail());
        data.setRole("USER");

        response.setData(data);

        return response;
    }

    /** To Get all Users **/

    @GetMapping
    public List<UserEntity> getAllUsers() {
        return userBusiness.getAllUsers();
    }

    // Delete a user (Admin only) //

    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        return userBusiness.deleteUserById(id);
    }

    @GetMapping("/me")
    public UserEntity getMyProfile() {
        return userBusiness.getMyProfile();
    }

}
