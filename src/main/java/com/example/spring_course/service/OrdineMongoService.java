package com.example.spring_course.service;

import com.example.spring_course.model.DocumentOrdineRequest;
import com.example.spring_course.model.DocumentOrdineResponse;
import com.example.spring_course.repository.OrdineMongoRepository;
import com.example.spring_course.repository.model.OrdineDocument;
import com.example.spring_course.service.dto.GetOrdineResponseDTO;
import com.example.spring_course.service.mapper.OrdineMongoMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;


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


    public DocumentOrdineResponse storico(String id) {

        OrdineDocument document = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                NOT_FOUND,
                                "Ordine not found: " +
                                        id
                        )
                );



        OrdineDocument updated = repository.save(document);
        return mapper.toResponse(updated);
    }
}