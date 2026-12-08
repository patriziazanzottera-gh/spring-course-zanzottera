package com.example.spring_course;


import com.example.spring_course.client.VerificaCapClient;
import com.example.spring_course.model.CreateClienteResponse;
import com.example.spring_course.model.VerificaCapResponse;
import com.example.spring_course.repository.ClienteRepository;
import com.example.spring_course.repository.model.ClienteEntity;
import com.example.spring_course.service.ClienteService;
import com.example.spring_course.service.dto.CreateClienteRequestDTO;
import com.example.spring_course.service.dto.CreateClienteResponseDTO;
import com.example.spring_course.service.mapper.ClienteMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;
import java.util.Random;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class VerificaCapTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Autowired
    private VerificaCapClient verificaCapClient;

    @InjectMocks
    private ClienteService clienteService;

    @Mock
    private ClienteMapper clienteMapper;

    @Test
    public void testCreaClienteconVerificaCapOK() {
        Long oid = new Random().nextLong();
        CreateClienteRequestDTO createClienteRequestDTO = new CreateClienteRequestDTO();
        createClienteRequestDTO.setEmail("cat75.zan@gmail.it");
        createClienteRequestDTO.setCitta("Legnano");
        createClienteRequestDTO.setTelefono("3254789415");
        createClienteRequestDTO.setCap("20025");
        createClienteRequestDTO.setIndirizzo("Via Genova 56");
        createClienteRequestDTO.setNome("Nome");
        createClienteRequestDTO.setCognome("Cognome");

        VerificaCapResponse verificaCapResponse = verificaCapClient.verificaCap(createClienteRequestDTO.getCap());
        assertTrue(verificaCapResponse.isValido());

        when(clienteRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(clienteMapper.dtoToEntity(any(CreateClienteRequestDTO.class)))
                .thenAnswer(invocation -> {
                    CreateClienteRequestDTO dto = invocation.getArgument(0);
                    ClienteEntity entity = new ClienteEntity();
                    entity.setEmail(dto.getEmail());
                    entity.setNome(dto.getNome());
                    entity.setIndirizzo(dto.getIndirizzo());
                    entity.setCognome(dto.getCognome());
                    entity.setTelefono(dto.getTelefono());
                    entity.setCap(dto.getCap());
                    entity.setId(oid);

                    return entity;
                });

        when(clienteRepository.save(any(ClienteEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        when(clienteMapper.entityToDTO(any(ClienteEntity.class)))
                .thenAnswer(invocation -> {
                    ClienteEntity entity = invocation.getArgument(0);
                    CreateClienteResponseDTO dto = new CreateClienteResponseDTO();
                    dto.setId(entity.getId());
                    dto.setEmail(entity.getEmail());
                    dto.setNome(entity.getNome());
                    dto.setCognome(entity.getCognome());
                    dto.setIndirizzo(entity.getIndirizzo());
                    dto.setTelefono(entity.getTelefono());
                    dto.setCap(entity.getCap());

                    return dto;
                });
        CreateClienteResponseDTO saved = clienteService.createCliente(createClienteRequestDTO);
        assertNotNull(saved);
        assertEquals(createClienteRequestDTO.getEmail(), saved.getEmail());
    }

    @Test
    public void testCreaClienteconVerificaCapKO() {

        CreateClienteRequestDTO createClienteRequestDTO = new CreateClienteRequestDTO();
        createClienteRequestDTO.setEmail("cat75.zan@gmail.it");
        createClienteRequestDTO.setCitta("Legnano");
        createClienteRequestDTO.setTelefono("3254789415");
        createClienteRequestDTO.setCap("00000");
        createClienteRequestDTO.setIndirizzo("Via Genova 56");
        createClienteRequestDTO.setNome("Nome");
        createClienteRequestDTO.setCognome("Cognome");

        VerificaCapResponse verificaCapResponse = verificaCapClient.verificaCap(createClienteRequestDTO.getCap());
        assertFalse(verificaCapResponse.isValido());
    }
}
