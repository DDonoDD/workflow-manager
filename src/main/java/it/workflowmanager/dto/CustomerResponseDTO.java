package it.workflowmanager.dto;

public record CustomerResponseDTO(

        Long id,
        String firstName,
        String lastName,
        String companyName,
        String email,
        String phone,
        String vatNumber,
        String address,
        String city

) {
}