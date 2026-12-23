package it.workflowmanager.integration.holidays;

import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import it.workflowmanager.exception.ExternalApiException;

@Component
public class NagerDateClient {

    private final RestClient restClient;

    public NagerDateClient() {
        this.restClient = RestClient.builder()
                .baseUrl("https://nagerholidays.com/api/v4")
                .build();
    }

    public HolidayResponse[] getPublicHolidays(int year, String countryCode) {

        try {

            HolidayResponse[] response = restClient.get()
                    .uri("/Holidays/{countryCode}/{year}", countryCode, year)
                    .retrieve()
                    .body(HolidayResponse[].class);

            if (response == null) {
                throw new ExternalApiException(
                        "Nager.Date ha restituito una risposta vuota."
                );
            }

            return response;

        } catch (RestClientResponseException e) {

            throw new ExternalApiException(
                    "Nager.Date ha restituito un errore HTTP: "
                            + e.getStatusCode().value()
            );

        } catch (ResourceAccessException e) {

            throw new ExternalApiException(
                    "Impossibile raggiungere Nager.Date. Verificare la connessione."
            );

        } catch (RestClientException e) {

            throw new ExternalApiException(
                    "Errore durante la comunicazione con Nager.Date."
            );
        }
    }
}