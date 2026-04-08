package com.example.demo.Service;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.DTO.CreateUserDto;
import com.example.demo.DTO.UserResponceDTO;
import com.example.demo.DTO.changeRoleDTO;
import com.example.demo.Entity.User;
import com.example.demo.Enums.Role;
import com.example.demo.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor

public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;



    public List<UserResponceDTO> findAllUsers() {
            List<User> users = userRepository.findAll();
        return users.stream()
            .map(user->modelMapper.map(user, UserResponceDTO.class))
            .toList();
        
    }

    public User register(CreateUserDto user) {
        if(userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Пользователь с таким именем уже существует");
        }
        if(userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }
        User currentUser  = User.builder()
            .password(passwordEncoder.encode(user.getPassword()))
            .username(user.getUsername())
            .email(user.getEmail())
            .role(Role.USER)
            .build();

        return userRepository.save(currentUser);
    }

    public User changeRole(changeRoleDTO dto, Long userId ) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        if(user.getRole().equals(dto.getRole())) {
            throw new RuntimeException("Пользователь уже имеет роль " + dto.getRole());
        }
        
        user.setRole(dto.getRole());

        return userRepository.save(user);
    }

        public UserResponceDTO findById(Long id) {
            User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            return modelMapper.map(user, UserResponceDTO.class);
        
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Пользователь не найден");
        }
        userRepository.deleteById(id);
    }


}
