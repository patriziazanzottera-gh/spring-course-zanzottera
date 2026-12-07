package com.example.spring_course.model;

import com.example.spring_course.repository.model.Stato;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record DocumentOrdineRequest (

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