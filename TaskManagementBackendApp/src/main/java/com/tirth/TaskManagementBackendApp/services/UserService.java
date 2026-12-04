package com.tirth.TaskManagementBackendApp.services;

import com.tirth.TaskManagementBackendApp.dtos.LoginRequestDTO;
import com.tirth.TaskManagementBackendApp.dtos.LoginResponseDTO;
import com.tirth.TaskManagementBackendApp.dtos.UserRequestDTO;
import com.tirth.TaskManagementBackendApp.dtos.UserResponseDTO;
import com.tirth.TaskManagementBackendApp.entity.User;
import com.tirth.TaskManagementBackendApp.exceptions.PasswordMissMatchException;
import com.tirth.TaskManagementBackendApp.exceptions.UserAlreadyExistsException;
import com.tirth.TaskManagementBackendApp.exceptions.UserNotFoundException;
import com.tirth.TaskManagementBackendApp.reposetories.TaskRepository;
import com.tirth.TaskManagementBackendApp.reposetories.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, TaskRepository taskRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // registration service
    public UserResponseDTO register(UserRequestDTO userRequestDTO) {
        String email = userRequestDTO.getEmail();
        String password = userRequestDTO.getPassword();

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("User with " + email + " already exists!!!");
        }

        User newUser = new User();
        newUser.setEmail(email);
        newUser.setPassword(passwordEncoder.encode(password));

        User savedUser = userRepository.save(newUser);
        return userToUserResponseDTO(savedUser);
    }

    // login service
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
        String email = loginRequestDTO.getEmail();
        String password = loginRequestDTO.getPassword();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with " + email + " not found!!!"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new PasswordMissMatchException("Incorrect password!!!");
        }

        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
        loginResponseDTO.setId(user.getId());
        loginResponseDTO.setEmail(user.getEmail());

        return loginResponseDTO;
    }

    // update user password
    public UserResponseDTO updatePassword(Authentication authentication, UserRequestDTO userRequestDTO) {
        String email = authentication.getName();
        String newPassword = userRequestDTO.getPassword();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with " + email + " not found!!!"));

        user.setPassword(passwordEncoder.encode(newPassword));
        User updatedUser = userRepository.save(user);
        return userToUserResponseDTO(updatedUser);
    }

    // delete user
    @Transactional
    public String deleteUser(Authentication authentication) {
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with " + email + " not found!!!"));

        taskRepository.deleteAllByUser(user);
        userRepository.delete(user);

        return "User account and associated tasks deleted Successfully!!!";
    }

    // User -> UserResponseDTO mapper method
    private static UserResponseDTO userToUserResponseDTO(User user) {
        UserResponseDTO userResponseDTO = new UserResponseDTO();
        userResponseDTO.setId(user.getId());
        userResponseDTO.setEmail(user.getEmail());

        return userResponseDTO;
    }
}
