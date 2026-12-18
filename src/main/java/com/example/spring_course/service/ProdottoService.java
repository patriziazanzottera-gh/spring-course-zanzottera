package com.example.spring_course.service;

import com.example.spring_course.exception.AppException;
import com.example.spring_course.repository.ProdottoRepository;
import com.example.spring_course.repository.model.ProdottoEntity;
import com.example.spring_course.service.dto.CreateProdottoRequestDTO;
import com.example.spring_course.service.dto.CreateProdottoResponseDTO;
import com.example.spring_course.service.dto.GetProdottoResponseDTO;
import com.example.spring_course.service.dto.ListProdottoResponseDTO;
import com.example.spring_course.service.mapper.ProdottoMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProdottoService {

    private final ProdottoRepository prodottoRepository;
    private final ProdottoMapper prodottoMapper;

    public CreateProdottoResponseDTO createProdotto(CreateProdottoRequestDTO prodottoRequestDTO) {

        prodottoRepository.findByCodice(prodottoRequestDTO.getCodice()).ifPresent(prodotto -> {
            log.error("Prodotto già esistente {}",prodottoRequestDTO.getCodice());
            throw new AppException("Prodotto " + prodottoRequestDTO.getCodice() + " già presente",
                    HttpStatus.CONFLICT
            );
        });

        ProdottoEntity prodottoEntity = prodottoMapper.dtoToEntity(prodottoRequestDTO);
        prodottoRepository.save(prodottoEntity);
        log.info("Nessun prodotto trovato, lo creo {}",prodottoEntity.getId());
        return prodottoMapper.entityToDTO(prodottoEntity);
    }

    public GetProdottoResponseDTO getById(Long id) {

        ProdottoEntity entity = prodottoRepository.findById(id).orElseThrow(()->new AppException("Prodotto " + id + " non trovato ", HttpStatus.NOT_FOUND));
        log.info("Prodotto trovato {}",entity.getId());
        return prodottoMapper.entityToDTOGet(entity);
    }

    public ResponseEntity<List<ListProdottoResponseDTO>> getAll() {

        List<ProdottoEntity> entities = prodottoRepository.findAll();;

        if (entities.isEmpty()) {
            log.info("Nessun Prodotto trovato ");
            ResponseEntity.ok(Collections.emptyList());
        }

        log.info("Trovati {}",entities.size() + " prodotti");
        return ResponseEntity.ok(entities.stream()
                .map(prodottoMapper::listProdottoResponseToListProdottoResponseDTO)
                .collect(Collectors.toList()));
    }

}