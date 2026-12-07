package com.example.spring_course.service.mapper;

import com.example.spring_course.model.DocumentOrdineRequest;
import com.example.spring_course.model.DocumentOrdineResponse;
import com.example.spring_course.repository.model.OrdineDocument;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;

@Component
public class OrdineMongoMapper {

    public OrdineDocument toDocument(DocumentOrdineRequest request) {

        OrdineDocument document = new OrdineDocument();

        document.setOrdineId(request.ordineId());
        document.setCodiceOrdine(request.codiceOrdine());
        document.setUsername(request.username());
        document.setOperazione(request.operazione());
        document.setStatoPrecedente(request.statoPrecedente());
        document.setStatoNuovo(request.statoNuovo());
        document.setDescrizione(request.descrizione());
        document.setTimestamp(request.timestamp());

        return document;
    }

    public DocumentOrdineResponse toResponse(OrdineDocument document) {

        return new DocumentOrdineResponse(
                document.getId(),
                document.getOrdineId(),
                document.getCodiceOrdine(),
                document.getUsername(),
                document.getOperazione(),
                document.getStatoPrecedente(),
                document.getStatoNuovo(),
                document.getDescrizione(),
                document.getTimestamp()
        );
    }
}

