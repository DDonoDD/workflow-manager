package it.workflowmanager.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import it.workflowmanager.dto.UserRequestDTO;
import it.workflowmanager.dto.UserUpdateRequestDTO;
import it.workflowmanager.dto.UserResponseDTO;
import it.workflowmanager.dto.RoleUpdateRequestDTO;
import it.workflowmanager.entity.enums.Role;
import it.workflowmanager.service.UserService;
import jakarta.validation.Valid;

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
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO createUser(
            @Valid @RequestBody UserRequestDTO userRequest) {
        return userService.createUser(userRequest);
    }

    @PutMapping("/api/users/{id}")
    public UserResponseDTO updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequestDTO userRequest) {
        return userService.updateUser(id, userRequest);
    }

    @PatchMapping("/api/users/{id}/role")
    public UserResponseDTO updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody RoleUpdateRequestDTO request) {

        return userService.updateUserRole(id, request.getRole());
    }

    @PostMapping(
            value = "/api/users/{id}/profile-photo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public UserResponseDTO updateProfilePhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {

        return userService.updateProfilePhoto(id, file);
    }

    @DeleteMapping("/api/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
    }
}