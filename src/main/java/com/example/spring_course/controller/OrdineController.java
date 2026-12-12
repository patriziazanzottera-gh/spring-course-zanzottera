package com.example.spring_course.controller;

import com.example.spring_course.model.*;
import com.example.spring_course.repository.model.Stato;
import com.example.spring_course.repository.model.StatoDocument;
import com.example.spring_course.service.OrdineMongoService;
import com.example.spring_course.service.OrdineService;
import com.example.spring_course.service.dto.*;
import com.example.spring_course.service.mapper.OrdineMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user")
@Tag(name="OrdineController", description = "Controller per CRUD sull' ordine")
public class OrdineController {

    private static final Logger logger = LoggerFactory.getLogger(OrdineController.class);
    private final OrdineMapper ordineMapper;
    private final OrdineService service;
    private final OrdineMongoService mongoService;

    @Operation(summary = "crea un nuovo ordine con uno o più prodotti")
    @ApiResponse(responseCode = "201"
            , description = "Created"
            , content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE
            , schema =  @Schema(implementation = CreateOrdineResponse.class)
            , examples = @ExampleObject("""
               {
                   "cliente": {
                     "cap": "20100",
                     "citta": "Milano",
                     "cognome": "Pansa",
                     "email": "giampaolo.pansa@email.it",
                     "id": 1,
                     "indirizzo": "Via Roma 10",
                     "nome": "Giampaolo",
                     "telefono": "3331234567"
                   },
                   "codiceOrdine": "ORD-2026-0008",
                   "dataOrdine": "2026-12-07T11:05:20.6598925",
                   "id": 8,
                   "prodotti": [
                     {
                       "codice": "221545",
                       "descrizione": "sono buone",
                       "disponibile": true,
                       "id": 3,
                       "nome": "Olive ascolane",
                       "prezzo": 51.0
                     },
                     {
                       "codice": "65487972",
                       "descrizione": "Mr Radar",
                       "disponibile": true,
                       "id": 4,
                       "nome": "Marmellata di Lampone",
                       "prezzo": 9.0
                     }
                   ],
                   "stato": "RICEVUTO",
                   "totale": 129.0
                 }
            """)
    ))
    @Transactional
    @PostMapping("/ordini")
    public ResponseEntity<CreateOrdineResponse> createOrdine(@Valid @RequestBody CreateOrdineRequest ordineRequest) {
        CreateOrdineResponseDTO ordineResponseDTO = service.createOrdine(ordineMapper.toRequestDTO(ordineRequest));
       // Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        //String username = authentication.getName();
        //log.info("Creo il documentoMongo", ordineResponseDTO.getId());
        //mongoService.createDocument(ordineResponseDTO.getId(), ordineResponseDTO.getCodiceOrdine(), Stato.RICEVUTO.name(), "", StatoDocument.CREAZIONE.name(), username);
        CreateOrdineResponse userResponse = ordineMapper.dtoToResponse(ordineResponseDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

    @Operation(summary = "Dettaglio Ordine")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200"
                    , description = "OK"
                    , content = @Content(
                        mediaType = MediaType.APPLICATION_JSON_VALUE
                        , schema = @Schema(implementation = GetOrdineResponse.class)
                        , examples = @ExampleObject("""
                              "cliente": {
                              "cap": "20100",
                              "citta": "Milano",
                              "cognome": "Pansa",
                              "email": "giampaolo.pansa@email.it",
                              "id": 1,
                              "indirizzo": "Via Roma 10",
                              "nome": "Giampaolo",
                              "telefono": "3331234567"
                            },
                            "codiceOrdine": "ORD-2026-0008",
                            "dataOrdine": "2026-12-07T11:05:20.659893",
                            "id": 8,
                            "prodotti": [
                              {
                                "codice": "221545",
                                "descrizione": "sono buone",
                                "disponibile": false,
                                "id": 3,
                                "nome": "Olive ascolane",
                                "prezzo": 51.0
                              },
                              {
                                "codice": "65487972",
                                "descrizione": "Mr Radar",
                                "disponibile": true,
                                "id": 4,
                                "nome": "Marmellata di Lampone",
                                "prezzo": 9.0
                              }
                            ],
                            "stato": "RICEVUTO",
                            "totale": 129.0
                          }
                   """)
            )),
            @ApiResponse(responseCode = "404"
                    , description = "NOT_FOUND"
                    , content = @Content(
                        mediaType = MediaType.APPLICATION_JSON_VALUE
                        , schema = @Schema(implementation = GetOrdineResponse.class)
                        , examples = @ExampleObject("""
                            {
                               "appErrorCode": "Not Found",
                               "appErrorMessage": "Ordine 80 non trovato ",
                               "httpStatusCode": "404 NOT_FOUND",
                               "path": "/api/ordini/80",
                               "timestamp": "2026-12-07T12:16:36.3217726"
                             }
                   """)
            ))
    })
    @GetMapping("/ordini/{id}")
    public ResponseEntity<GetOrdineResponse> getOrdineById(@PathVariable("id") Long id) {
        GetOrdineResponseDTO getOrdineResponseDTO = service.getById(id);
        GetOrdineResponse getOrdineResponse = ordineMapper.dtoToResponseGet(getOrdineResponseDTO);

        return ResponseEntity.status(HttpStatus.OK).body(getOrdineResponse);
    }

    @Operation(summary = "Fornito uno stato, recupera la lista degli ordini")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "400"
                    , description = "BAD_REQUEST"
                    , content = @Content(
                         mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = ListOrdineResponse.class)
                    , examples = @ExampleObject("""
                         {
                            "appErrorCode": "Bad Request",
                            "appErrorMessage": "Stato non ammesso",
                            "httpStatusCode": "400 BAD_REQUEST",
                            "path": "/api/ordini/",
                            "timestamp": "2026-12-07T12:28:57.4410589"
                          }
                    """)
            )),
            @ApiResponse(responseCode = "200"
                    , description = "OK"
                    , content = @Content(
                         mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = GetOrdineResponse.class)
                    , examples = @ExampleObject("""
                              []
                     """)
            )),
            @ApiResponse(responseCode = "200"
                    , description = "OK"
                    , content = @Content(
                          mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = ListOrdineResponse.class)
                    , examples = @ExampleObject("""
                       [
                         {
                           "cliente": {
                             "cap": "20100",
                             "citta": "Milano",
                             "cognome": "Pansa",
                             "email": "giampaolo.pansa@email.it",
                             "id": 1,
                             "indirizzo": "Via Roma 10",
                             "nome": "Giampaolo",
                             "telefono": "3331234567"
                           },
                           "codiceOrdine": "ORD-2026-0008",
                           "dataOrdine": "2026-12-07T11:05:20.659893",
                           "id": 8,
                           "prodotti": null,
                           "stato": "RICEVUTO",
                           "totale": 129.0
                         },
                         {
                           "cliente": {
                             "cap": "20120",
                             "citta": "Rogoredo",
                             "cognome": "Vieri",
                             "email": "bobo.vieri@email.it",
                             "id": 2,
                             "indirizzo": "Via Pavia 10",
                             "nome": "Bobo",
                             "telefono": "3334254669"
                           },
                           "codiceOrdine": "ORD-2026-0009",
                           "dataOrdine": "2026-12-07T11:27:37.514184",
                           "id": 9,
                           "prodotti": null,
                           "stato": "RICEVUTO",
                           "totale": 129.0
                         }
                      ]
                    """)
            ))
    })
    @GetMapping("/ordini/")
    public ResponseEntity<List<ListOrdineResponse>> getOrdiniByStato(@RequestParam("stato") String stato) {

        List<ListOrdineResponse> ordineResponseList = service.getByStato(stato)
                .getBody()
                .stream()
                .map(ordineMapper::dtoToResponseList)
                .collect(Collectors.toList());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ordineResponseList);
    }

    @Operation(summary = "Aggiorna lo stato")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200"
                    , description = "OK"
                    , content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = PatchStatoResponse.class)
                    , examples = @ExampleObject("""                       
                        {
                           "cliente": {
                             "cap": "20100",
                             "citta": "Milano",
                             "cognome": "Pansa",
                             "email": "giampaolo.pansa@email.it",
                             "id": 1,
                             "indirizzo": "Via Roma 10",
                             "nome": "Giampaolo",
                             "telefono": "3331234567"
                           },
                           "codiceOrdine": "ORD-2026-0008",
                           "dataOrdine": "2026-12-07T11:05:20.659893",
                           "id": 8,
                           "prodotti": [
                             {
                               "codice": "221545",
                               "descrizione": "sono buone",
                               "disponibile": false,
                               "id": 3,
                               "nome": "Olive ascolane",
                               "prezzo": 51.0
                             },
                             {
                               "codice": "65487972",
                               "descrizione": "Mr Radar",
                               "disponibile": true,
                               "id": 4,
                               "nome": "Marmellata di Lampone",
                               "prezzo": 9.0
                             }
                           ],
                           "stato": "IN_LAVORAZIONE",
                           "totale": 129.0
                         }
                    """)
            )),
            @ApiResponse(responseCode = "400"
                    , description = "BAD_REQUEST"
                    , content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = PatchStatoResponse.class)
                    , examples = @ExampleObject("""
                       {
                         "appErrorCode": "Bad Request",
                         "appErrorMessage": "Stato non ammesso",
                         "httpStatusCode": "400 BAD_REQUEST",
                         "path": "/api/ordini/4/stato",
                         "timestamp": "2026-11-21T12:42:30.9919171"
                       }
                    """)
            )),
            @ApiResponse(responseCode = "400"
                    , description = "BAD_REQUEST"
                    , content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = PatchStatoResponse.class)
                    , examples = @ExampleObject("""
                       {
                           "appErrorCode": "Not Found",
                           "appErrorMessage": "Ordine 6 non trovato ",
                           "httpStatusCode": "404 NOT_FOUND",
                           "path": "/api/ordini/6/stato",
                           "timestamp": "2026-11-22T09:47:29.8954498"
                       }
                    """)
            )),

            @ApiResponse(responseCode = "409"
                    , description = "CONFLICT"
                    , content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = PatchStatoResponse.class)
                    , examples = @ExampleObject("""
                        {
                               "appErrorCode": "Conflict",
                               "appErrorMessage": "Ordine 8 non modificato, stato non ammesso ",
                               "httpStatusCode": "409 CONFLICT",
                               "path": "/api/ordini/8/stato",
                               "timestamp": "2026-12-07T12:50:56.3364463"
                             }
                    """)
            ))
    })
    @PatchMapping("/ordini/{id}/stato")
    public ResponseEntity<PatchStatoResponse> patchStato(@PathVariable("id") Long id, @RequestBody String stato) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        PatchStatoResponseDTO patchStatoResponseDTO = service.patchStato(id, stato);
        PatchStatoResponse patchStatoResponse = ordineMapper.dtoToResponsePatch(patchStatoResponseDTO);
        log.info("Creo il documentoMongo", patchStatoResponseDTO.getId());
        String operazione = StatoDocument.CAMBIO_STATO.name();
        if (stato.equals(Stato.ANNULLATO.name())) {
            operazione = StatoDocument.ANNULLAMENTO.name();
        }
        mongoService.createDocument(patchStatoResponseDTO.getId(), patchStatoResponseDTO.getCodiceOrdine(),stato, patchStatoResponse.getStatoVecchio().name(), operazione, username);
        return ResponseEntity.status(HttpStatus.OK).body(patchStatoResponse);
    }

    @Operation(summary = "Per ogni stato restituisce il numero di ordini")
    @ApiResponse(responseCode = "201"
            , description = "Created"
            , content = @Content(
            mediaType = MediaType.APPLICATION_JSON_VALUE
            , schema =  @Schema(implementation = CreateOrdineResponse.class)
            , examples = @ExampleObject("""
               [
                   {
                     "numeroOrdini": 4,
                     "stato": "SPEDITO"
                   },
                   {
                     "numeroOrdini": 1,
                     "stato": "RICEVUTO"
                   }
                 ]
            """)
    ))
    @GetMapping("/ordini/statistiche/stato")
    public ResponseEntity<List<StatisticheStatoResponse>> statisticheStato() {

        List<StatisticheStatoResponse> statisticheStatoResponse = service.statisticheStato().stream()
                .map(ordineMapper::dtoToResponseStatistiche)
                .collect(Collectors.toList());

        return ResponseEntity.ok(statisticheStatoResponse);
    }

    @Operation(summary = "Ordini per Cliente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200"
                    , description = "OK"
                    , content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = GetOrdineResponse.class)
                    , examples = @ExampleObject("""
                              "cliente": {
                              "cap": "20100",
                              "citta": "Milano",
                              "cognome": "Pansa",
                              "email": "giampaolo.pansa@email.it",
                              "id": 1,
                              "indirizzo": "Via Roma 10",
                              "nome": "Giampaolo",
                              "telefono": "3331234567"
                            },
                            "codiceOrdine": "ORD-2026-0008",
                            "dataOrdine": "2026-12-07T11:05:20.659893",
                            "id": 8,
                            "prodotti": [
                              {
                                "codice": "221545",
                                "descrizione": "sono buone",
                                "disponibile": false,
                                "id": 3,
                                "nome": "Olive ascolane",
                                "prezzo": 51.0
                              },
                              {
                                "codice": "65487972",
                                "descrizione": "Mr Radar",
                                "disponibile": true,
                                "id": 4,
                                "nome": "Marmellata di Lampone",
                                "prezzo": 9.0
                              }
                            ],
                            "stato": "RICEVUTO",
                            "totale": 129.0
                          }
                   """)
            ))
    })
    @GetMapping("/ordini/clienti/{clienteId}")
    public ResponseEntity<List<ListOrdineResponse>> getOrdiniByClienteId(@PathVariable("clienteId") Long clienteId) {
        List<ListOrdineResponse> ordineResponseList = service.getByClienteId(clienteId)
                .getBody()
                .stream()
                .map(ordineMapper::dtoToResponseList)
                .collect(Collectors.toList());

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ordineResponseList);
    }
}
