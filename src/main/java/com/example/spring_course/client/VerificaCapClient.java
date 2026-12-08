package com.example.spring_course.client;

import com.example.spring_course.exception.AppException;
import com.example.spring_course.model.VerificaCapResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor

public class VerificaCapClient {

    private final RestClient restClient;

    public VerificaCapResponse verificaCap(String cap) {
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/indirizzi/verifica")
                            .queryParam("cap", cap)
                            .build())
                    .retrieve()
                    .body(VerificaCapResponse.class);

        } catch (RestClientException ex) {
            ex.printStackTrace();
            throw new AppException(
                    "Errore nella chiamata al servizio esterno",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }
}