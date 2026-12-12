package com.example.spring_course;

import com.example.spring_course.exception.AppException;
import com.example.spring_course.model.CreateOrdineResponse;
import com.example.spring_course.model.GetOrdineResponse;
import com.example.spring_course.repository.ClienteRepository;
import com.example.spring_course.repository.OrdineRepository;
import com.example.spring_course.repository.ProdottoRepository;
import com.example.spring_course.repository.model.*;
import com.example.spring_course.service.OrdineService;
import com.example.spring_course.service.dto.*;
import com.example.spring_course.service.mapper.OrdineMapper;
import com.example.spring_course.service.mapper.RigaOrdineMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrdineTest {

    @Mock
    private OrdineRepository ordineRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ProdottoRepository prodottoRepository;

    @InjectMocks
    private OrdineService ordineService;

    @Mock
    private OrdineMapper ordineMapper;

    @Mock
    private RigaOrdineMapper rigaOrdineMapper;

    @Test
    public void testCreaOrdineCheckTotale() {
        Long id = new Random().nextLong();
        CreateOrdineRequestDTO createOrdineRequestDTO = new CreateOrdineRequestDTO();
        createOrdineRequestDTO.setClienteId(0L);

        List<ProdottoOrdineRequestDTO> prodottoOrdineRequestDTOList = new ArrayList<>();
        ProdottoOrdineRequestDTO prodottoOrdineRequestDTO1 = new ProdottoOrdineRequestDTO();
        prodottoOrdineRequestDTO1.setProdottoId(0L);
        prodottoOrdineRequestDTO1.setQuantita(1);
        prodottoOrdineRequestDTOList.add(prodottoOrdineRequestDTO1);
        ProdottoOrdineRequestDTO prodottoOrdineRequestDTO2 = new ProdottoOrdineRequestDTO();
        prodottoOrdineRequestDTO2.setProdottoId(1L);
        prodottoOrdineRequestDTO2.setQuantita(2);
        prodottoOrdineRequestDTOList.add(prodottoOrdineRequestDTO2);

        createOrdineRequestDTO.setProdotti(prodottoOrdineRequestDTOList);

        ProdottoEntity prodotto1 = mock(ProdottoEntity.class);
        when(prodotto1.getNome()).thenReturn("Marmellata di fragole");
        when(prodotto1.getPrezzo()).thenReturn(12.1);

        ProdottoEntity prodotto2 = mock(ProdottoEntity.class);
        when(prodotto2.getNome()).thenReturn("Frullatore aerospaziale");
        when(prodotto2.getPrezzo()).thenReturn(1587.99);

        when(prodottoRepository.findByAvalaibleId(0L)).thenReturn(Optional.of(prodotto1));
        when(prodottoRepository.findByAvalaibleId(1L)).thenReturn(Optional.of(prodotto2));

        ClienteEntity cliente = mock(ClienteEntity.class);
        when(clienteRepository.findById(0L)).thenReturn(Optional.of(cliente));

        when(ordineMapper.dtoToEntity(any(CreateOrdineRequestDTO.class))).thenReturn(new OrdineEntity());
        when(rigaOrdineMapper.dtoToEntity(any(RigaOrdineDTO.class)))
                .thenAnswer(invocation -> {
                    RigaOrdineDTO dto = invocation.getArgument(0);
                    Double totaleRiga = dto.getPrezzoUnitario() * dto.getQuantita();
                    RigaOrdineEntity riga = new RigaOrdineEntity();
                    riga.setTotaleRiga(totaleRiga);

                    return riga;
                });
        when(ordineRepository.save(any(OrdineEntity.class)))
                .thenAnswer(invocation -> {
                    OrdineEntity entity = invocation.getArgument(0);

                    if (entity.getId() == null) {
                        entity.setId(id);
                    }
                    return entity;
                });
        CreateOrdineResponseDTO responseDTO = new CreateOrdineResponseDTO();

        doReturn(responseDTO)
                .when(ordineMapper)
                .responseToDTO(any(CreateOrdineResponse.class));

        CreateOrdineResponseDTO saved = ordineService.createOrdine(createOrdineRequestDTO);
        assertNotNull(saved);
        ArgumentCaptor<CreateOrdineResponse> captor = ArgumentCaptor.forClass(CreateOrdineResponse.class);
        verify(ordineMapper).responseToDTO(captor.capture());
        CreateOrdineResponse ordineResponse = captor.getValue();
        assertNotNull(ordineResponse);
        assertEquals(3188.08, ordineResponse.getTotale());
        assertEquals(Stato.RICEVUTO, ordineResponse.getStato());
        assertEquals(id, ordineResponse.getId());
    }

    @Test
    public void checkCreateOrdineNoCliente() {

        CreateOrdineRequestDTO createOrdineRequestDTO = new CreateOrdineRequestDTO();

        List<ProdottoOrdineRequestDTO> prodottoOrdineRequestDTOList = new ArrayList<>();
        ProdottoOrdineRequestDTO prodottoOrdineRequestDTO1 = new ProdottoOrdineRequestDTO();
        prodottoOrdineRequestDTO1.setProdottoId(0L);
        prodottoOrdineRequestDTO1.setQuantita(1);
        prodottoOrdineRequestDTOList.add(prodottoOrdineRequestDTO1);

        ProdottoOrdineRequestDTO prodottoOrdineRequestDTO2 = new ProdottoOrdineRequestDTO();
        prodottoOrdineRequestDTO2.setProdottoId(1L);
        prodottoOrdineRequestDTO2.setQuantita(2);
        prodottoOrdineRequestDTOList.add(prodottoOrdineRequestDTO2);

        createOrdineRequestDTO.setProdotti(prodottoOrdineRequestDTOList);
        when(ordineMapper.dtoToEntity(any(CreateOrdineRequestDTO.class))).thenReturn(new OrdineEntity());
        when(rigaOrdineMapper.dtoToEntity(any(RigaOrdineDTO.class)))
                .thenAnswer(invocation -> {
                    RigaOrdineDTO dto = invocation.getArgument(0);

                    Double totaleRiga = dto.getPrezzoUnitario() * dto.getQuantita();
                    RigaOrdineEntity riga = new RigaOrdineEntity();
                    riga.setTotaleRiga(totaleRiga);

                    return riga;
                });

        Long clienteId = 100L;
        ProdottoEntity prodotto1 = new ProdottoEntity();
        prodotto1.setNome("Marmellata di fragole");
        prodotto1.setPrezzo(1.20);

        ProdottoEntity prodotto2 = new ProdottoEntity();
        prodotto2.setNome("Aciugamario");
        prodotto2.setPrezzo(66.6);

        when(prodottoRepository.findByAvalaibleId(0L)).thenReturn(Optional.of(prodotto1));
        when(prodottoRepository.findByAvalaibleId(1L)).thenReturn(Optional.of(prodotto2));

        when(clienteRepository.findById(clienteId)).thenReturn(Optional.empty());

        createOrdineRequestDTO.setClienteId(clienteId);
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> ordineService.createOrdine(createOrdineRequestDTO)
        );
        verify(clienteRepository).findById(clienteId);
        verify(ordineRepository, never()).save(any());
    }

    @Test
    public void checkCreateOrdineNoProdotto() {

        CreateOrdineRequestDTO createOrdineRequestDTO = new CreateOrdineRequestDTO();

        List<ProdottoOrdineRequestDTO> prodottoOrdineRequestDTOList = new ArrayList<>();
        ProdottoOrdineRequestDTO prodottoOrdineRequestDTO1 = new ProdottoOrdineRequestDTO();
        prodottoOrdineRequestDTO1.setProdottoId(0L);
        prodottoOrdineRequestDTO1.setQuantita(1);
        prodottoOrdineRequestDTOList.add(prodottoOrdineRequestDTO1);

        ProdottoOrdineRequestDTO prodottoOrdineRequestDTO2 = new ProdottoOrdineRequestDTO();
        prodottoOrdineRequestDTO2.setProdottoId(1L);
        prodottoOrdineRequestDTO2.setQuantita(2);
        prodottoOrdineRequestDTOList.add(prodottoOrdineRequestDTO2);

        createOrdineRequestDTO.setProdotti(prodottoOrdineRequestDTOList);
        when(ordineMapper.dtoToEntity(any(CreateOrdineRequestDTO.class))).thenReturn(new OrdineEntity());
        when(rigaOrdineMapper.dtoToEntity(any(RigaOrdineDTO.class)))
                .thenAnswer(invocation -> {
                    RigaOrdineDTO dto = invocation.getArgument(0);

                    Double totaleRiga = dto.getPrezzoUnitario() * dto.getQuantita();
                    RigaOrdineEntity riga = new RigaOrdineEntity();
                    riga.setTotaleRiga(totaleRiga);

                    return riga;
                });

        Long clienteId = 100L;
        ProdottoEntity prodotto1 = new ProdottoEntity();
        prodotto1.setNome("Marmellata di fragole");
        prodotto1.setPrezzo(1.20);

        //non serve perchè ho deciso che non esiste
        /*
        ProdottoEntity prodotto2 = new ProdottoEntity();
        prodotto2.setNome("Aciugamario");
        prodotto2.setPrezzo(66.6);
        */
        when(prodottoRepository.findByAvalaibleId(0L)).thenReturn(Optional.of(prodotto1));
        when(prodottoRepository.findByAvalaibleId(1L)).thenReturn(Optional.empty());

        //inutile , già ci spacchiamo
        /*
        ClienteEntity cliente = new ClienteEntity();
        cliente.setCap("20025");
        cliente.setCitta("Legnano");
        cliente.setNome("Gino");
        cliente.setCognome("Bramieri");
        cliente.setIndirizzo("Via Ariosto 5");
        cliente.setTelefono("33355577744");
        when(clienteRepository.findById(clienteId)).thenReturn(Optional.of(cliente));
*/
        createOrdineRequestDTO.setClienteId(clienteId);
        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> ordineService.createOrdine(createOrdineRequestDTO)
        );
        assertEquals("Prodotto non trovato o non disponibile", exception.getMessage());
        verify(prodottoRepository).findByAvalaibleId(1L);
        verify(ordineRepository, never()).save(any());
    }

    @Test
    public void getExistingOrdine() {
        Long idOrdine = 1L;
        OrdineEntity ordine = new OrdineEntity();
        ordine.setId(idOrdine);

        ClienteEntity cliente = new ClienteEntity();

        cliente.setId(10L);
        cliente.setNome("Gino");
        cliente.setCognome("Bramieri");

        ordine.setCliente(cliente);
        ordine.setRigaOrdine(new ArrayList<>());
        when(ordineRepository.findById(idOrdine)).thenReturn(Optional.of(ordine));

        GetOrdineResponseDTO responseDTO = new GetOrdineResponseDTO();
        when(ordineMapper.responseToDTOGet(any(GetOrdineResponse.class)))
                .thenReturn(responseDTO);

        GetOrdineResponseDTO result = ordineService.getById(idOrdine);
        assertNotNull(result);
        assertSame(responseDTO, result);

        verify(ordineRepository).findById(idOrdine);

        verify(ordineMapper).responseToDTOGet(any(GetOrdineResponse.class));
    }

    @Test
    public void getNotExistingOrdine() {
        Long idOrdine = 1L;
        OrdineEntity ordine = new OrdineEntity();
        ordine.setId(idOrdine);

        when(ordineRepository.findById(idOrdine)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> ordineService.getById(idOrdine)
        );
        assertNotNull(exception);
        verify(ordineRepository).findById(idOrdine);
        verifyNoInteractions(ordineMapper);
    }

    @Test
    public void testPatchStatoNotAllowed() {
        Long idOrdine = 1L;
        OrdineEntity ordine = new OrdineEntity();
        ordine.setId(idOrdine);
        ordine.setStato(Stato.SPEDITO);
        ordine.setRigaOrdine(new ArrayList<RigaOrdineEntity>());

        when(ordineRepository.findById(idOrdine)).thenReturn(Optional.of(ordine));

        AppException exception = assertThrows(
                AppException.class,
                () -> ordineService.patchStato(idOrdine, Stato.IN_LAVORAZIONE.name())
        );
        assertNotNull(exception);
        assertEquals("Ordine " + idOrdine + " non modificato, stato non ammesso ", exception.getMessage() );
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode() );
    }

    @Test
    public void testGetOrdiniByCliente() {
        Long idOrdine = 1L;
        Long idCliente = 100L;
        OrdineEntity ordine = new OrdineEntity();
        ordine.setId(idOrdine);
        ordine.setStato(Stato.SPEDITO);
        ordine.setRigaOrdine(new ArrayList<RigaOrdineEntity>());

        ClienteEntity cliente = new ClienteEntity();

        cliente.setId(idCliente);
        cliente.setNome("Gino");
        cliente.setCognome("Bramieri");
        ordine.setCliente(cliente);
        when(ordineRepository.findByClienteId(idCliente)).thenReturn(List.of(ordine));

        GetClienteResponseDTO clienteDTO = new GetClienteResponseDTO();
        clienteDTO.setId(idCliente);
        clienteDTO.setNome("Gino");
        clienteDTO.setCognome("Bramieri");

        ListOrdineResponseDTO ordineDTO = new ListOrdineResponseDTO();
        ordineDTO.setCliente(clienteDTO);
        ordineDTO.setId(idOrdine);

        when(ordineMapper.listOrdineResponseToListOrdineResponseDTO(any(OrdineEntity.class)))
                .thenReturn(ordineDTO);

        ResponseEntity<List<ListOrdineResponseDTO>> ordiniResponseDTO = ordineService.getByClienteId(idCliente);

        assertNotNull(ordiniResponseDTO);
        assertEquals(HttpStatus.OK, ordiniResponseDTO.getStatusCode());

        assertNotNull(ordiniResponseDTO.getBody());
        assertEquals(1, ordiniResponseDTO.getBody().size());
        assertNotNull(ordiniResponseDTO.getBody().get(0).getCliente());
        assertEquals(idCliente, ordiniResponseDTO.getBody().get(0).getCliente().getId());
    }
}
