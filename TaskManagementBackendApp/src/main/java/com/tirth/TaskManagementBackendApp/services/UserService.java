package com.tirth.TaskManagementBackendApp.services;

import com.tirth.TaskManagementBackendApp.dtos.LoginRequestDTO;
import com.tirth.TaskManagementBackendApp.dtos.LoginResponseDTO;
import com.tirth.TaskManagementBackendApp.dtos.RegistrationRequestDTO;
import com.tirth.TaskManagementBackendApp.dtos.RegistrationResponseDTO;
import com.tirth.TaskManagementBackendApp.entity.User;
import com.tirth.TaskManagementBackendApp.exceptions.PasswordMissMatchException;
import com.tirth.TaskManagementBackendApp.exceptions.UserAlreadyExistsException;
import com.tirth.TaskManagementBackendApp.exceptions.UserNotFoundException;
import com.tirth.TaskManagementBackendApp.reposetories.TaskRepository;
import com.tirth.TaskManagementBackendApp.reposetories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    @Autowired
    public UserService(UserRepository userRepository, TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    // registration service
    public RegistrationResponseDTO register(RegistrationRequestDTO registrationRequestDTO) {
        String email = registrationRequestDTO.getEmail();
        String password = registrationRequestDTO.getPassword();

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("User with " + email + " already exists!!!");
        }

        User newUser = new User();
        newUser.setEmail(email);
        newUser.setPassword(password);

        User savedUser = userRepository.save(newUser);
        RegistrationResponseDTO registrationResponseDTO = new RegistrationResponseDTO();
        registrationResponseDTO.setId(savedUser.getId());
        registrationResponseDTO.setEmail(savedUser.getEmail());

        return registrationResponseDTO;
    }

    // login service
    public LoginResponseDTO login(LoginRequestDTO loginRequestDTO) {
        String email = loginRequestDTO.getEmail();
        String password = loginRequestDTO.getPassword();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with " + email + " not found!!!"));

        if (!password.equals(user.getPassword())) {
            throw new PasswordMissMatchException("Incorrect password!!!");
        }

        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
        loginResponseDTO.setId(user.getId());
        loginResponseDTO.setEmail(user.getEmail());

        return loginResponseDTO;
    }

    // update user registration
    public RegistrationResponseDTO updateUser(RegistrationRequestDTO registrationRequestDTO) {
        String email = registrationRequestDTO.getEmail();
        String newPassword = registrationRequestDTO.getPassword();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with " + email + " not found!!!"));

        user.setPassword(newPassword);

        User updatedUser = userRepository.save(user);
        RegistrationResponseDTO registrationResponseDTO = new RegistrationResponseDTO();
        registrationResponseDTO.setId(updatedUser.getId());
        registrationResponseDTO.setEmail(updatedUser.getEmail());

        return registrationResponseDTO;
    }

    // delete user
    @Transactional
    public String deleteUser(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with " + email + " not found!!!"));

        taskRepository.deleteAllByUser(user);
        userRepository.delete(user);

        return "User account and associated tasks deleted Successfully!!!";
    }
}
