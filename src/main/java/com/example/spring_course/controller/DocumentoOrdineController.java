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
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/user/ordini/")
@Tag(name="DocumentoOrdineController")
public class DocumentoOrdineController {

    private final OrdineMongoService service;
    private final OrdineMongoMapper mapper;

    @GetMapping("/{id}/storico")
    public ResponseEntity<List<DocumentOrdineResponse>> storico(@PathVariable Long id) {
        List<DocumentOrdineResponse> documents = service.storico(id);
        return ResponseEntity.ok(documents);
    }

}