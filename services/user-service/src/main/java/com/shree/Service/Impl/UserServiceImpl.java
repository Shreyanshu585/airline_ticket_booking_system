package com.shree.Service.Impl;

import com.shree.Model.User;
import com.shree.Repository.UserRepository;
import com.shree.Service.UserService;
import com.shree.mapper.UserMapper;
import com.shree.payload.DTO.UserDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
  private final UserRepository userRepository;


    @Override
    public UserDTO getUserByEmail(String email) throws Exception {
        User user = userRepository.findByEmail(email);
        if(user == null){
            throw new Exception("user not with email ");

        }
        return UserMapper.toDTO(user);
    }

    @Override
    public UserDTO getUserById(Long id) throws Exception {
        User user =userRepository.findById(id).orElseThrow(() -> new Exception("user not found with id "+id));

        return UserMapper.toDTO(user);
    }

    @Override
    public List<UserDTO> getAllUsers() {
     List<User> user = userRepository.findAll();
        return UserMapper.toDTOList(user);
    }
}
