package com.shree.Service;

import com.shree.payload.DTO.UserDTO;
import com.shree.payload.response.AuthResponse;

public interface AuthService {
    AuthResponse login(String email , String password) throws Exception;
    AuthResponse signup(UserDTO req) throws Exception;


}
