package com.example.spring_course.controller;

import com.example.spring_course.model.DocumentOrdineResponse;
import com.example.spring_course.service.OrdineMongoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RequiredArgsConstructor
@RestController
@RequestMapping("/api/ordini/")
@Tag(name="DocumentoOrdineController")
public class DocumentoOrdineController {

    private final OrdineMongoService service;

    @GetMapping("/{id}/storico")
    public DocumentOrdineResponse storico(@PathVariable String id) {
        return service.storico(id);
    }

}