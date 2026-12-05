package com.shree.Service;

import com.shree.Model.User;
import com.shree.payload.DTO.UserDTO;

import java.util.List;

public interface UserService {
 UserDTO getUserByEmail(String email) throws Exception;
 UserDTO getUserById(Long id) throws Exception;
 List<UserDTO> getAllUsers();


}
