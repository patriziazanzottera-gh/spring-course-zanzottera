package com.example.spring_course.service.mapper;

import com.example.spring_course.model.*;
import com.example.spring_course.repository.model.OrdineEntity;
import com.example.spring_course.repository.model.RigaOrdineEntity;
import com.example.spring_course.service.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class RigaOrdineMapper {

    @Mapping(target = "totaleRiga", expression = "java(calcolaTotale(rigaOrdineRequest.getPrezzoUnitario(), rigaOrdineRequest.getQuantita()))")
    public abstract CreateRigaOrdineRequestDTO toRequestDTO (CreateRigaOrdineRequest rigaOrdineRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ordine", ignore = true)
    @Mapping(target = "prodotto", ignore = true)
    @Mapping(target = "totaleRiga", expression = "java(calcolaTotale(rigaOrdineDTO.getPrezzoUnitario(), rigaOrdineDTO.getQuantita()))")
    public abstract RigaOrdineEntity dtoToEntity(RigaOrdineDTO rigaOrdineDTO);

    public Double calcolaTotale(Double prezzoUnitario, Integer quantita) {
        return prezzoUnitario*quantita;
    }
}