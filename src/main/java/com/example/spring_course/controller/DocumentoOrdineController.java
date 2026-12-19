package com.example.spring_course.controller;

import com.example.spring_course.model.DocumentOrdineResponse;
import com.example.spring_course.model.GetClienteResponse;
import com.example.spring_course.model.GetOrdineResponse;
import com.example.spring_course.model.ListOrdineResponse;
import com.example.spring_course.service.OrdineMongoService;
import com.example.spring_course.service.mapper.OrdineMapper;
import com.example.spring_course.service.mapper.OrdineMongoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/ordini/")
@Tag(name="DocumentoOrdineController", description = "Gestione dei documenti e dello storico ordini")
public class DocumentoOrdineController {

    private final OrdineMongoService service;

    /*
    se cambio lo user all'interno di mongo e faccio la chiamata con Bruno ottengo

    {
          "appErrorCode": "Internal Server Error",
          "appErrorMessage": "Access Denied",
          "httpStatusCode": "500 INTERNAL_SERVER_ERROR",
          "path": "/api/user/ordini/5/storico",
          "timestamp": "2026-12-19T11:26:56.6597114"
        }
     */
    @PreAuthorize("@ordineSecurity.isOwner(#id, authentication)")
    @GetMapping("/{id}/storico")
    @Operation(summary = "Elenca i documenti legati ad un ordine - storico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200"
                    , description = "OK"
                    , content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = DocumentOrdineResponse.class)
                    , examples = @ExampleObject("""
                              [
                  {
                    "id": "6b2586dbc437642f3fe24750",
                    "ordineId": 10,
                    "codiceOrdine": "ORD-2026-0010",
                    "username": "patrizia",
                    "operazione": "CREAZIONE",
                    "statoPrecedente": "",
                    "statoNuovo": "RICEVUTO",
                    "descrizione": "Creato ordine 10",
                    "timestamp": "2026-12-18T20:17:47.177"
                  }
                ]
                """)
            )),
            @ApiResponse(responseCode = "500"
                    , description = "INTERNAL_SERVER_ERROR"
                    , content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE
                    , schema = @Schema(implementation = DocumentOrdineResponse.class)
                    , examples = @ExampleObject("""
                            {
                               "appErrorCode": "Internal Server Error",
                                "appErrorMessage": "Access Denied",
                                "httpStatusCode": "500 INTERNAL_SERVER_ERROR",
                                "path": "/api/user/ordini/5/storico",
                                "timestamp": "2026-12-19T11:39:45.0341758"
                             }
                   """)
            ))
    })
    public ResponseEntity<List<DocumentOrdineResponse>> storico(@PathVariable Long id) {
        List<DocumentOrdineResponse> documents = service.storico(id);
        return ResponseEntity.ok(documents);
    }

}