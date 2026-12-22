package it.workflowmanager.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import it.workflowmanager.dto.UserRequestDTO;
import it.workflowmanager.dto.UserResponseDTO;
import it.workflowmanager.entity.User;
import it.workflowmanager.repository.UserRepository;
import it.workflowmanager.exception.ResourceNotFoundException;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
}


    public List<UserResponseDTO> getAllUsers() {

    return userRepository.findAll()
            .stream()
            .map(this::convertToDTO)
            .toList();
}

   public UserResponseDTO getUserById(Long id) {

    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("Utente non trovato con ID: " + id));

  return convertToDTO(user);
   }

    public UserResponseDTO createUser(UserRequestDTO userRequest) {

    User user = new User();

    user.setFirstName(userRequest.getFirstName());
    user.setLastName(userRequest.getLastName());
    user.setEmail(userRequest.getEmail());
    user.setPassword(passwordEncoder.encode(userRequest.getPassword()));

    User savedUser = userRepository.save(user);

    return convertToDTO(savedUser);
}

    public UserResponseDTO updateUser(Long id, UserRequestDTO userRequest) {

    User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Utente non trovato con ID: " + id));

    user.setFirstName(userRequest.getFirstName());
    user.setLastName(userRequest.getLastName());
    user.setEmail(userRequest.getEmail());
    user.setPassword(passwordEncoder.encode(userRequest.getPassword()));

    User updatedUser = userRepository.save(user);

    return convertToDTO(updatedUser);
}

    public void deleteUser(Long id) {

    User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Utente non trovato con ID: " + id));

    userRepository.delete(user);
}

private UserResponseDTO convertToDTO(User user) {

    return new UserResponseDTO(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail(),
            user.getProfilePhoto()
    );
}

}