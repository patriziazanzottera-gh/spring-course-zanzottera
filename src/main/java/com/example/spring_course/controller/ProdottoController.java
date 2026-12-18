package com.example.spring_course.controller;

import com.example.spring_course.model.*;
import com.example.spring_course.service.ProdottoService;
import com.example.spring_course.service.dto.CreateProdottoResponseDTO;
import com.example.spring_course.service.dto.GetProdottoResponseDTO;
import com.example.spring_course.service.mapper.ProdottoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user")
@Tag(name="ProdottoController", description = "Controller per CRUD sul prodotto")
public class ProdottoController {

    private final ProdottoMapper prodottoMapper;
    private final ProdottoService service;
    private static final Logger logger = LoggerFactory.getLogger(ProdottoController.class);

    @Operation(summary = "Inserisce un prodotto")
    @ApiResponse(responseCode = "201"
            , description = "Created"
            , content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE
            , schema =  @Schema(implementation = CreateProdottoResponse.class)
            , examples = @ExampleObject("""
                {
                         "id":"1",
                         "codice":"1225667",
                         "nome":"Marmellata di Lamponi",
                         "descrizione":"Puo contenere fosfati",
                         "prezzo":"5",
                         "disponibile":"true"
                }
            """)
    ))
    @PostMapping("/prodotti")
    public ResponseEntity<CreateProdottoResponse> createProdotto(@Valid @RequestBody CreateProdottoRequest prodottoRequest) {
        CreateProdottoResponseDTO prodottoResponseDTO = service.createProdotto(prodottoMapper.toRequestDTO(prodottoRequest));
        CreateProdottoResponse prodottoResponse = prodottoMapper.dtoToResponse(prodottoResponseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(prodottoResponse);
    }

    @Operation(summary = "Recupera un Prodotto")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200"
                    , description = "OK"
                    , content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE
                                    , schema = @Schema(implementation = GetProdottoResponse.class)
                                    , examples = @ExampleObject("""
                                        {
                                                 "id":"1",
                                                 "codice":"1225667",
                                                 "nome":"Marmellata di Lamponi",
                                                 "descrizione":"Puo contenere fosfati",
                                                 "prezzo":"5",
                                                 "disponibile":"true"
                                        }
                                    """)
            )),
            @ApiResponse(responseCode = "400"
                    , description = "NOT_FOUND"
                    , content = @Content(
                                    mediaType = MediaType.APPLICATION_JSON_VALUE
                                    , schema = @Schema(implementation = GetProdottoResponse.class)
                                    , examples = @ExampleObject("""
                                        {
                                           "appErrorCode": "Not Found",
                                           "appErrorMessage": "Prodotto 5677788 non trovato ",
                                           "httpStatusCode": "404 NOT_FOUND",
                                           "path": "/api/prodotti/1488",
                                           "timestamp": "2026-11-21T11:45:57.3921928"
                                         }
                                    """)
            ))
    })
    @GetMapping("/prodotti/{id}")
    public ResponseEntity<GetProdottoResponse> getProdottoById(@PathVariable("id") Long id) {
        GetProdottoResponseDTO getProdottoResponseDTO = service.getById(id);
        GetProdottoResponse getProdottoResponse = prodottoMapper.dtoToGetResponse(getProdottoResponseDTO);

        return ResponseEntity.status(HttpStatus.OK).body(getProdottoResponse);
    }

    @Operation(summary = "Elenca i prodotti")
    @ApiResponse(responseCode = "200"
            , description = "OK"
            , content = @Content(
                 mediaType = MediaType.APPLICATION_JSON_VALUE
            , schema = @Schema(implementation = ListProdottoResponse.class)
            , examples = @ExampleObject("""
                [
                   {
                      "id": 1,
                      "nome": "Tizio",
                      "cognome": "Rosa",
                      "email": "tizio.rosa@teleport.com",
                      "telefono": "0234567",
                      "indirizzo": "Via dei Noiosi, 0",
                      "citta": "Pisa",
                      "cap": "20317"
                   },
                   {
                     "id": 2,
                      "nome": "Tizio",
                      "cognome": "Blu",
                      "email": "tizio.blu@teleport.com",
                      "telefono": "0234567",
                      "indirizzo": "Via dei Pericolosi, 0",
                      "citta": "Como",
                      "cap": "20307"
                   }
                ]
             """)
            )
    )
    @GetMapping("/prodotti")
    public ResponseEntity<List<ListProdottoResponse>> getAllProdotti() {

        List<ListProdottoResponse> prodottoResponseList = service.getAll()
                .getBody()
                .stream()
                .map(prodottoMapper::dtoToResponseList)
                .collect(Collectors.toList());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(prodottoResponseList);
    }

}
