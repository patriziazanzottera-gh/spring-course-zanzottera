package com.example.spring_course.service.mapper;

import com.example.spring_course.model.*;
import com.example.spring_course.repository.model.ClienteEntity;
import com.example.spring_course.service.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class ClienteMapper {

    public abstract CreateClienteRequestDTO toRequestDTO (CreateClienteRequest clienteRequest);
    public abstract CreateClienteResponse dtoToResponse (CreateClienteResponseDTO clienteResponseDTO);
    public abstract ClienteEntity responseDTOToEntity (GetClienteResponseDTO clienteResponseDTO);
    public abstract GetClienteResponse dtoToGetResponse (GetClienteResponseDTO clienteResponseDTO);
    public abstract ClienteEntity dtoToEntity (CreateClienteRequestDTO clienteRequestDTO);
    public abstract GetClienteResponseDTO entityToDTOGet (ClienteEntity clientEntity);
    public abstract ListClienteResponseDTO listClienteResponseToListClienteResponseDTO(ClienteEntity clienteEntity);
    public abstract ListClienteResponse dtoToResponseList(ListClienteResponseDTO listClienteResponseDTO);
    public abstract CreateClienteResponseDTO responseToDTO(CreateClienteResponse any);

    public CreateClienteResponseDTO entityToDTO (ClienteEntity clienteEntity) {
        CreateClienteResponseDTO createClienteResponseDTO = new CreateClienteResponseDTO();
        createClienteResponseDTO.setCap(clienteEntity.getCap());
        createClienteResponseDTO.setTelefono(clienteEntity.getTelefono());
        createClienteResponseDTO.setNome(clienteEntity.getNome());
        createClienteResponseDTO.setCognome(clienteEntity.getCognome());
        createClienteResponseDTO.setCitta(clienteEntity.getCitta());
        createClienteResponseDTO.setIndirizzo(clienteEntity.getIndirizzo());
        createClienteResponseDTO.setId(clienteEntity.getId());
        createClienteResponseDTO.setEmail(clienteEntity.getEmail());
        return  createClienteResponseDTO;
    }
}