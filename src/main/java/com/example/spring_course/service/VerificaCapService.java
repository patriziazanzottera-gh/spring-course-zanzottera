package com.example.spring_course.service;

import com.example.spring_course.client.VerificaCapClient;
import com.example.spring_course.model.VerificaCapResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VerificaCapService {

    private final VerificaCapClient verificaCapClient;

    public VerificaCapResponse verificaCap(String cap) {

        return verificaCapClient.verificaCap(cap);
    }
}