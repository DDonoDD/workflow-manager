package it.workflowmanager.integration.metals;

import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import it.workflowmanager.exception.ExternalApiException;

@Component
public class GoldApiClient {

    private final RestClient restClient;

    public GoldApiClient() {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.gold-api.com")
                .build();
    }

    public MetalPriceResponse getMetalPrice(String metalSymbol) {

        try {

            MetalPriceResponse response = restClient.get()
                    .uri("/price/{symbol}/EUR", metalSymbol)
                    .retrieve()
                    .body(MetalPriceResponse.class);

            if (response == null) {
                throw new ExternalApiException(
                        "Gold API ha restituito una risposta vuota."
                );
            }

            return response;

        } catch (RestClientResponseException e) {

            throw new ExternalApiException(
                    "Gold API ha restituito un errore HTTP: "
                            + e.getStatusCode().value()
            );

        } catch (ResourceAccessException e) {

            throw new ExternalApiException(
                    "Impossibile raggiungere Gold API. Verificare la connessione."
            );

        } catch (RestClientException e) {

            throw new ExternalApiException(
                    "Errore durante la comunicazione con Gold API."
            );
        }
    }
}