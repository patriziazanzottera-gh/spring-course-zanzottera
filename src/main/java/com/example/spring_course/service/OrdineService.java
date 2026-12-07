package com.example.spring_course.service;

import com.example.spring_course.exception.AppException;
import com.example.spring_course.model.CreateOrdineResponse;
import com.example.spring_course.model.GetOrdineResponse;
import com.example.spring_course.model.PatchStatoResponse;
import com.example.spring_course.repository.ClienteRepository;
import com.example.spring_course.repository.OrdineRepository;
import com.example.spring_course.repository.ProdottoRepository;
import com.example.spring_course.repository.model.*;
import com.example.spring_course.service.dto.*;
import com.example.spring_course.service.mapper.ClienteMapper;
import com.example.spring_course.service.mapper.OrdineMapper;
import com.example.spring_course.service.mapper.ProdottoMapper;
import com.example.spring_course.service.mapper.RigaOrdineMapper;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrdineService {

    private final OrdineRepository ordineRepository;
    private final ProdottoRepository prodottoRepository;
    private final ClienteRepository clienteRepository;
    private final OrdineMapper ordineMapper;
    private final RigaOrdineMapper rigaOrdineMapper;

    private static String buildCode(Long id) {
        Instant today = Instant.now();
        int year = today.atZone(ZoneId.systemDefault()).getYear();
        String id4 = StringUtils.leftPad(""+id, 4,"0");
        return "ORD-"+year+"-"+id4;
    }

    @Transactional
    public CreateOrdineResponseDTO createOrdine(CreateOrdineRequestDTO ordineRequestDTO) {

        Double totale = 0.0;
        OrdineEntity ordineEntity = ordineMapper.dtoToEntity(ordineRequestDTO);
        ordineEntity.setStato(Stato.RICEVUTO);
        ordineEntity.setDataOrdine(LocalDateTime.now());
        ordineEntity.setCodiceOrdine("xx");
        List<RigaOrdineEntity> righeOrdineEntity = new ArrayList<>();
        List<ProdottoOrdineRequestDTO> prodottiRequestDTO = ordineRequestDTO.getProdotti();
        for (ProdottoOrdineRequestDTO prodottoRequestDTO : prodottiRequestDTO) {
            ProdottoEntity prodottoEntity = prodottoRepository.findByAvalaibleId(prodottoRequestDTO.getProdottoId())
                    .orElseThrow(() -> new RuntimeException("Prodotto non trovato o non disponibile"));
            RigaOrdineDTO rigaOrdineDTO = new RigaOrdineDTO(prodottoEntity.getNome(), prodottoRequestDTO.getQuantita(), prodottoEntity.getPrezzo());
            RigaOrdineEntity rigaOrdineEntity = rigaOrdineMapper.dtoToEntity(rigaOrdineDTO);
            rigaOrdineEntity.setOrdine(ordineEntity);
            rigaOrdineEntity.setProdotto(prodottoEntity);
            righeOrdineEntity.add(rigaOrdineEntity);
            totale += rigaOrdineEntity.getTotaleRiga();
        }

        ordineEntity.setRigaOrdine(righeOrdineEntity);
        ordineEntity.setTotale(totale);
        ordineEntity.setRigaOrdine(righeOrdineEntity);
        ClienteEntity cliente = clienteRepository
                .findById(ordineRequestDTO.getClienteId())
                .orElseThrow(() ->
                        new RuntimeException("Cliente non trovato"));

        ordineEntity.setCliente(cliente);
        ordineEntity = ordineRepository.save(ordineEntity);

        //una volta ottenuto l'id costruisco il codice ordine e lo sovrascrivo
        ordineEntity.setCodiceOrdine(buildCode(ordineEntity.getId()));

        ordineEntity = ordineRepository.save(ordineEntity);
        log.info("Ordine {} creato",ordineEntity.getId());
        CreateOrdineResponse ordineResponse = new CreateOrdineResponse(ordineEntity);

        return ordineMapper.responseToDTO(ordineResponse);
    }

    public GetOrdineResponseDTO getById(Long id) {

        OrdineEntity entity = ordineRepository.findById(id).orElseThrow(()->new AppException("Ordine " + id + " non trovato ", HttpStatus.NOT_FOUND));
        GetOrdineResponse getOrdineResponse = new GetOrdineResponse(entity);
        log.info("Ordine trovato {}",entity.getId());
        return ordineMapper.responseToDTOGet(getOrdineResponse);
    }

    public ResponseEntity<List<ListOrdineResponseDTO>> getByStato(String statoStr) {
        Stato stato = null;
        List<OrdineEntity> entities = null;
        //se lo stato non viene precisato resituisco tutto
        if (statoStr == null || statoStr.isEmpty()) {
            entities = ordineRepository.findAll();
        } else {
            try {
                stato = Stato.valueOf(statoStr);
            } catch (IllegalArgumentException e) {
                throw new AppException("Stato non ammesso", HttpStatus.BAD_REQUEST);
            }
            entities = ordineRepository.findByStato(stato);
        }

        if (entities.isEmpty()) {
            log.info("Nessun Ordine trovato per questo stato {}", statoStr);
            ResponseEntity.ok(Collections.emptyList());
        }

        log.info("Trovati {}",entities.size() + " ordini");
        return ResponseEntity.ok(entities.stream()
                .map(ordineMapper::listOrdineResponseToListOrdineResponseDTO)
                .collect(Collectors.toList()));
    }

    public PatchStatoResponseDTO patchStato(@Positive Long id, @NotNull String stato) {

        PatchStatoResponse patchStatoResponse = null;
        try {
            Stato.valueOf(stato);
        } catch (IllegalArgumentException e) {
            throw new AppException("Stato non ammesso", HttpStatus.BAD_REQUEST);
        }
        if (stato.equals(Stato.IN_LAVORAZIONE.name()) || stato.equals(Stato.SPEDITO.name()) || stato.equals(Stato.ANNULLATO.name()) ) {
            OrdineEntity entity = ordineRepository.findById(id).orElseThrow(()->new AppException("Ordine " + id + " non trovato ", HttpStatus.NOT_FOUND));
            if ( ((entity.getStato().equals(Stato.RICEVUTO) && stato.equals(Stato.IN_LAVORAZIONE.name()))) ||
                    ((entity.getStato().equals(Stato.IN_LAVORAZIONE)) && (stato.equals(Stato.SPEDITO.name()) || stato.equals(Stato.ANNULLATO.name()))) ) {
                int updated= ordineRepository.patchStato(id, stato);
                if (updated>=1) {
                    patchStatoResponse = new PatchStatoResponse(entity, Stato.valueOf(stato));
                    log.info("Ordine trovato {} ",entity.getId() + "Nuovo stato: " + stato);
                } else {
                    //l'id esiste, controllo già fatto, se mi restituisce 0 è andato male
                    throw new AppException("Ordine " + id + " non modificato, errore interno ", HttpStatus.INTERNAL_SERVER_ERROR);
                }

            } else {
                throw new AppException("Ordine " + id + " non modificato, stato non ammesso ", HttpStatus.CONFLICT);
            }
        } else {
            throw new AppException("Ordine " + id + " non modificato, stato non esistente ", HttpStatus.CONFLICT);
        }
        return ordineMapper.responseToDTOPatch(patchStatoResponse);
    }

    public List<StatisticheStatoResponseDTO> statisticheStato() {

        return ordineRepository.findNumeroOrdiniByStato()
                .stream()
                .map(s -> new StatisticheStatoResponseDTO(
                        s.getNumeroOrdini(),
                        s.getStato()
                ))
                .collect(Collectors.toList());
    }

    public ResponseEntity<List<ListOrdineResponseDTO>> getByClienteId(Long clienteId) {

        List<OrdineEntity> entities = ordineRepository.findByClienteId(clienteId);
        if (entities.isEmpty()) {
            log.info("Nessun Ordine trovato per questo cliente {}", clienteId);
            ResponseEntity.ok(Collections.emptyList());
        }

        log.info("Trovati {}",entities.size() + " ordini");
        return ResponseEntity.ok(entities.stream()
                .map(ordineMapper::listOrdineResponseToListOrdineResponseDTO)
                .collect(Collectors.toList()));
    }
}
