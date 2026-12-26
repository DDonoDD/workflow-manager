package it.workflowmanager.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import it.workflowmanager.dto.UserRequestDTO;
import it.workflowmanager.dto.UserUpdateRequestDTO;
import it.workflowmanager.dto.UserResponseDTO;
import it.workflowmanager.entity.User;
import it.workflowmanager.entity.enums.Role;
import it.workflowmanager.repository.UserRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ProfilePhotoService profilePhotoService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            ProfilePhotoService profilePhotoService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.profilePhotoService = profilePhotoService;
    }

    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        User user = findUser(id);
        return convertToDTO(user);
    }

    public UserResponseDTO createUser(UserRequestDTO userRequest) {

        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new IllegalArgumentException("Email già registrata.");
        }

        User user = new User();

        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));

        return convertToDTO(userRepository.save(user));
    }

    public UserResponseDTO updateUser(Long id, UserUpdateRequestDTO userRequest) {

        User user = findUser(id);

        User existingUser = userRepository.findByEmail(userRequest.getEmail())
                .orElse(null);

        if (existingUser != null && !existingUser.getId().equals(id)) {
            throw new IllegalArgumentException(
                    "Email già utilizzata da un altro utente.");
        }

        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());

        if (userRequest.getPassword() != null
                && !userRequest.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        }

        if (userRequest.getProfilePhoto() != null) {
            user.setProfilePhoto(userRequest.getProfilePhoto());
        }

        return convertToDTO(userRepository.save(user));
    }

    public UserResponseDTO updateUserRole(Long id, Role role) {

        if (role == null) {
            throw new IllegalArgumentException("Il ruolo è obbligatorio.");
        }

        User user = findUser(id);
        user.setRole(role);

        return convertToDTO(userRepository.save(user));
    }

    public UserResponseDTO updateProfilePhoto(Long id, MultipartFile file) {

        User user = findUser(id);

        String photoPath = profilePhotoService.storeProfilePhoto(file);

        user.setProfilePhoto(photoPath);

        return convertToDTO(userRepository.save(user));
    }

    public void deleteUser(Long id) {
        User user = findUser(id);
        userRepository.delete(user);
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Utente non trovato con ID: " + id));
    }

    private UserResponseDTO convertToDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getProfilePhoto(),
                user.getRole().name()
        );
    }
}