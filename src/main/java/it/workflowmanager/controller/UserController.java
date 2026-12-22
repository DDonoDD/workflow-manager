package it.workflowmanager.controller;

import java.util.List;

import it.workflowmanager.dto.UserResponseDTO;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import it.workflowmanager.dto.UserRequestDTO;

import it.workflowmanager.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;


@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/api/users")
public List<UserResponseDTO> getAllUsers() {
    return userService.getAllUsers();
}

    @GetMapping("/api/users/{id}")
public UserResponseDTO getUserById(@PathVariable Long id) {
    return userService.getUserById(id);
}

    @PostMapping("/api/users")
public UserResponseDTO createUser(@Valid @RequestBody UserRequestDTO userRequest) {
    return userService.createUser(userRequest);
}

    @PutMapping("/api/users/{id}")
public UserResponseDTO updateUser(
        @PathVariable Long id,
        @Valid @RequestBody UserRequestDTO userRequest) {

    return userService.updateUser(id, userRequest);
}

    @DeleteMapping("/api/users/{id}")
public void deleteUser(@PathVariable Long id) {
    userService.deleteUser(id);

}
}