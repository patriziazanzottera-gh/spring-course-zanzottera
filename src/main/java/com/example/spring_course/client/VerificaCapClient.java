package com.example.spring_course.client;

import com.example.spring_course.exception.AppException;
import com.example.spring_course.model.VerificaCapResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;

@Slf4j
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

        } catch (ResourceAccessException ex) {

            if (isTimeout(ex)) {
                throw new AppException(
                        "Timeout durante la verifica del CAP",
                        HttpStatus.GATEWAY_TIMEOUT
                );
            }

            throw new AppException(
                    "Servizio esterno non disponibile",
                    HttpStatus.SERVICE_UNAVAILABLE
            );

        } catch (RestClientException ex) {
            log.error("Errore nella chiamata al servizio esterno", ex);
            throw new AppException(
                    "Errore nella chiamata al servizio esterno",
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
    }

    private boolean isTimeout(Throwable ex) {
        Throwable cause = ex;

        while (cause != null) {
            if (cause instanceof HttpTimeoutException ||
                    cause instanceof SocketTimeoutException) {
                return true;
            }

            cause = cause.getCause();
        }

        return false;
    }
}