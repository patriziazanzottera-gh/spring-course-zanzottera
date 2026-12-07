package com.example.spring_course.model;

import java.time.LocalDateTime;

public record DocumentOrdineResponse(

        String id,
        Long ordineId,
        String codiceOrdine,
        String username,
        String operazione,
        String statoPrecedente,
        String statoNuovo,
        String descrizione,
        LocalDateTime timestamp
){}