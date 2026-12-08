package com.example.spring_course.model;

import lombok.Data;

@Data
public class VerificaCapResponse {

    private String cap;
    private String comune;
    private boolean valido;

}