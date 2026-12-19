package com.example.spring_course.controller;

import com.example.spring_course.model.DocumentOrdineResponse;
import com.example.spring_course.model.ListOrdineResponse;
import com.example.spring_course.service.OrdineMongoService;
import com.example.spring_course.service.mapper.OrdineMapper;
import com.example.spring_course.service.mapper.OrdineMongoMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/ordini/")
@Tag(name="DocumentoOrdineController")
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
    public ResponseEntity<List<DocumentOrdineResponse>> storico(@PathVariable Long id) {
        List<DocumentOrdineResponse> documents = service.storico(id);
        return ResponseEntity.ok(documents);
    }

}