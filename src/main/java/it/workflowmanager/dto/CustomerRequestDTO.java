package it.workflowmanager.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record CustomerRequestDTO(

        @Size(max = 100, message = "Il nome non può superare 100 caratteri.")
        String firstName,

        @Size(max = 100, message = "Il cognome non può superare 100 caratteri.")
        String lastName,

        @Size(max = 150, message = "La ragione sociale non può superare 150 caratteri.")
        String companyName,

        @Email(message = "Inserire un indirizzo email valido.")
        @Size(max = 150, message = "L'email non può superare 150 caratteri.")
        String email,

        @Size(max = 30, message = "Il telefono non può superare 30 caratteri.")
        String phone,

        @Size(max = 30, message = "La partita IVA non può superare 30 caratteri.")
        String vatNumber,

        @Size(max = 255, message = "L'indirizzo non può superare 255 caratteri.")
        String address,

        @Size(max = 100, message = "La città non può superare 100 caratteri.")
        String city

) {

    public CustomerRequestDTO {
        firstName = normalize(firstName);
        lastName = normalize(lastName);
        companyName = normalize(companyName);
        email = normalize(email);
        phone = normalize(phone);
        vatNumber = normalize(vatNumber);
        address = normalize(address);
        city = normalize(city);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    @AssertTrue(message = "Inserire nome e cognome per un privato oppure la ragione sociale per un'azienda.")
    public boolean isCustomerTypeValid() {

        boolean hasCompanyName =
                companyName != null && !companyName.isBlank();

        boolean hasFirstName =
                firstName != null && !firstName.isBlank();

        boolean hasLastName =
                lastName != null && !lastName.isBlank();

        return hasCompanyName || (hasFirstName && hasLastName);
    }
}