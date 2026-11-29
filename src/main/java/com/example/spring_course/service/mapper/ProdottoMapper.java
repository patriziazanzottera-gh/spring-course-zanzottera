package com.example.spring_course.service.mapper;

import com.example.spring_course.model.CreateProdottoRequest;
import com.example.spring_course.model.CreateProdottoResponse;
import com.example.spring_course.model.GetProdottoResponse;
import com.example.spring_course.model.ListProdottoResponse;
import com.example.spring_course.repository.model.ProdottoEntity;
import com.example.spring_course.service.dto.CreateProdottoRequestDTO;
import com.example.spring_course.service.dto.CreateProdottoResponseDTO;
import com.example.spring_course.service.dto.GetProdottoResponseDTO;
import com.example.spring_course.service.dto.ListProdottoResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class ProdottoMapper {

    public abstract CreateProdottoRequestDTO toRequestDTO (CreateProdottoRequest prodottoRequest);
    public abstract CreateProdottoResponse dtoToResponse (CreateProdottoResponseDTO prodottoResponseDTO);
    public abstract GetProdottoResponse dtoToGetResponse (GetProdottoResponseDTO prodottoResponseDTO);
    public abstract ProdottoEntity dtoToEntity (CreateProdottoRequestDTO prodottoRequestDTO);
    public abstract CreateProdottoResponseDTO entityToDTO (ProdottoEntity prodottoEntity);
    public abstract GetProdottoResponseDTO entityToDTOGet (ProdottoEntity prodottoEntity);
    public abstract ListProdottoResponseDTO listProdottoResponseToListProdottoResponseDTO(ProdottoEntity prodottoEntity);
    public abstract ListProdottoResponse dtoToResponseList(ListProdottoResponseDTO listProdottoResponseDTO);
}