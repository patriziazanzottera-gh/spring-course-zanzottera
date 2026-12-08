package com.example.spring_course.controller;

import com.example.spring_course.model.VerificaCapResponse;
import com.example.spring_course.service.VerificaCapService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/indirizzi")
public class VerificaCapController {

    private final VerificaCapService service;

    @GetMapping("/verifica/{cap}")
    public VerificaCapResponse verificaCap(@PathVariable String cap) {

        return service.verificaCap(cap);
    }
}