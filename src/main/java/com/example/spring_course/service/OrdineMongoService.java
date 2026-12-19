package com.example.spring_course.service;

import com.example.spring_course.exception.AppException;
import com.example.spring_course.model.DocumentOrdineResponse;
import com.example.spring_course.repository.OrdineMongoRepository;
import com.example.spring_course.repository.OrdineRepository;
import com.example.spring_course.repository.model.OrdineDocument;
import com.example.spring_course.repository.model.OrdineEntity;
import com.example.spring_course.repository.model.Stato;
import com.example.spring_course.repository.model.StatoDocument;
import com.example.spring_course.service.mapper.OrdineMapper;
import com.example.spring_course.service.mapper.OrdineMongoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrdineMongoService {

    private final OrdineMongoRepository repository;
    private final OrdineMongoMapper mapper;

    public OrdineMongoService(
            OrdineMongoRepository repository,
            OrdineMongoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }
  /* la response

          [
          {
            "id": "6b1816088e699589107d7e87",
            "ordineId": 9,
            "codiceOrdine": "ORD-2026-0009",
            "username": "admin",
            "operazione": "CREAZIONE",
            "statoPrecedente": "",
            "statoNuovo": "RICEVUTO",
            "descrizione": "Creato ordine 9",
            "timestamp": "2026-12-08T15:36:56.014"
          },
          {
            "id": "6b1816208e699589107d7e88",
            "ordineId": 9,
            "codiceOrdine": "ORD-2026-0009",
            "username": "admin",
            "operazione": "CAMBIO_STATO",
            "statoPrecedente": "RICEVUTO",
            "statoNuovo": "IN_LAVORAZIONE",
            "descrizione": "Creato ordine 9",
            "timestamp": "2026-12-08T15:37:20.374"
          }
        ]
   */
    public List<DocumentOrdineResponse> storico(Long ordineId) {

        List<OrdineDocument> documents = repository.findByOrdineId(ordineId);
        if (documents.isEmpty()) {
            log.info("Documento per ordine {} non trovato", ordineId);
            throw new AppException("Documento per ordine " + ordineId + " non trovato" , HttpStatus.NOT_FOUND);
        }
        log.info("Documento per ordine {} trovato", ordineId);
        return documents.stream()
                .map(mapper::toResponse)
                .collect(Collectors.toList());
    }

    public DocumentOrdineResponse createDocument(Long ordineId, String codiceOrdine, String statoNuovo, String statoVecchio, String operazione, String username) {
        OrdineDocument ordineDocument = new OrdineDocument();
        ordineDocument.setOperazione(operazione);
        ordineDocument.setCodiceOrdine(codiceOrdine);
        ordineDocument.setOrdineId(ordineId);
        ordineDocument.setTimestamp(LocalDateTime.now());
        ordineDocument.setDescrizione("Creato ordine " + ordineId);
        ordineDocument.setStatoNuovo(statoNuovo);
        ordineDocument.setStatoPrecedente(statoVecchio);
        ordineDocument.setUsername(username);
        repository.save(ordineDocument);
        return mapper.toResponse(ordineDocument);
    }

    public boolean isOwner(Long id, String username) {

        List<OrdineDocument> byOrdineIdAndUser = repository.findByOrdineIdAndUsername(id, username);
        if (byOrdineIdAndUser.isEmpty()) {
            return false;
        }
        return true;
    }
}