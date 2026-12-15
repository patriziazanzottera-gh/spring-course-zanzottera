package com.example.spring_course;

import com.example.spring_course.client.VerificaCapClient;
import com.example.spring_course.exception.AppException;
import com.example.spring_course.model.VerificaCapResponse;
import com.example.spring_course.repository.ClienteRepository;
import com.example.spring_course.repository.model.ClienteEntity;
import com.example.spring_course.service.ClienteService;
import com.example.spring_course.service.dto.CreateClienteRequestDTO;
import com.example.spring_course.service.dto.CreateClienteResponseDTO;
import com.example.spring_course.service.mapper.ClienteMapper;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockserver.integration.ClientAndServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

@SpringBootTest
@ActiveProfiles("flyway")
public class VerificaCapMockServerTest {

    private static ClientAndServer mockServer;

    @Autowired
    private VerificaCapClient verificaCapClient;

    @BeforeAll
    static void startServer() {
        mockServer = ClientAndServer.startClientAndServer(0);
    }

    @AfterAll
    static void stopServer() {
        mockServer.stop();
    }

    @BeforeEach
    void resetServer() {
        mockServer.reset();
    }

    @Test
    public void testVerificaCapOK() {
        mockServer
                .when(
                        request()
                                .withMethod("GET")
                                .withPath("/api/indirizzi/verifica")
                                .withQueryStringParameter("cap", "20025")
                )
                .respond(
                        response()
                                .withStatusCode(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("{\"valido\":true}")
                );

        VerificaCapResponse result = verificaCapClient.verificaCap("20025");
        assertNotNull(result);
        assertTrue(result.isValido());
    }

    @Test
    public void testVerificaCapKO() {

        mockServer
                .when(
                        request()
                                .withMethod("GET")
                                .withPath("/api/indirizzi/verifica")
                                .withQueryStringParameter("cap", "00000")
                )
                .respond(
                        response()
                                .withStatusCode(200)
                                .withHeader("Content-Type", "application/json")
                                .withBody("{\"valido\":false}")
                );
        VerificaCapResponse result = verificaCapClient.verificaCap("00000");
        assertNotNull(result);
        assertFalse(result.isValido());
    }

    @Test
    public void testInternalServerError() {

        RestClient restClient = RestClient.builder()
                .baseUrl("http://localhost:9999")
                .build();

        VerificaCapClient client = new VerificaCapClient(restClient);
        AppException exception = assertThrows(
                AppException.class,
                () -> client.verificaCap("00000")
        );

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode()
        );
    }

    /*
    in bruno
    http://localhost:1080/mockserver/expectation
        {
      "httpRequest": {
        "method": "GET",
        "path": "/api/indirizzi/verifica",
        "queryStringParameters": {
          "cap": ["20027"]
        }
      },
      "httpResponse": {
        "statusCode": 200,
        "headers": {
          "Content-Type": ["application/json"]
        },
        "body": {
          "cap": "20027",
          "comune": "",
          "valido": true
        },
         "delay": {
          "timeUnit": "SECONDS",
          "value": 10
        }
      }
    }
     */
    @Test
    public void testVerificaCapTimeout() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        RestClient restClient = RestClient.builder()
                .baseUrl("http://localhost:1080")
                .requestFactory(factory)
                .build();

        VerificaCapClient client = new VerificaCapClient(restClient);
        AppException exception = assertThrows(
                AppException.class,
                () -> client.verificaCap("20027")
        );
        assertEquals(
                HttpStatus.GATEWAY_TIMEOUT,
                exception.getStatusCode()
        );
    }
}
