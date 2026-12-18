package com.example.spring_course;

import com.example.spring_course.model.*;
import com.example.spring_course.repository.ClienteRepository;
import com.example.spring_course.repository.OrdineMongoRepository;
import com.example.spring_course.repository.OrdineRepository;
import com.example.spring_course.repository.ProdottoRepository;
import com.example.spring_course.repository.model.*;
import com.example.spring_course.service.dto.CreateClienteResponseDTO;
import com.example.spring_course.service.dto.CreateOrdineResponseDTO;
import com.example.spring_course.service.dto.CreateProdottoResponseDTO;
import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles({"test", "mongo"})
public class OrdineIntegrationTest extends AbstractIntegrationTest{

    @Value("${test.security.username}")
    private String username;

    @Value("${test.security.password}")
    private String password;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private OrdineMongoRepository repository;

    @Autowired
    private OrdineRepository ordineRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdottoRepository prodottoRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        clienteRepository.deleteAll();
        prodottoRepository.deleteAll();
    }

    @Test
    void testMongoConnection() {
        System.out.println("MONGO RUNNING: " + mongo.isRunning());
        System.out.println("MONGO URI: " + mongo.getReplicaSetUrl());

        try {
            Document result = mongoTemplate.executeCommand(
                    new Document("ping", 1)
            );

            System.out.println("MONGO PING: " + result);

        } catch (Exception e) {
            e.printStackTrace();
            fail("Connessione MongoDB fallita", e);
        }
    }

    @Test
    void testCreateOrdine() {

        ClienteEntity cliente = new ClienteEntity();
        cliente.setCap("20025");
        cliente.setCitta("Legnano");
        cliente.setCognome("Blu");
        cliente.setEmail("sciocca.ragazza@emil.it");
        cliente.setNome("Ciano");
        cliente.setTelefono("3204517899");
        cliente.setIndirizzo("Via Foresta 7");
        cliente = clienteRepository.save(cliente);

        List<ProdottoEntity> prodottoOrdineList = new ArrayList<ProdottoEntity>();
        ProdottoEntity prodottoUno = new ProdottoEntity();
        prodottoUno.setNome("Prodotto Uno");
        prodottoUno.setPrezzo(1.1);
        prodottoUno.setCodice("001");
        prodottoUno.setDescrizione("Prodotto Uno");
        prodottoUno.setDisponibile(true);

        prodottoRepository.save(prodottoUno);
        prodottoOrdineList.add(prodottoUno);

        ProdottoEntity prodottoDue = new ProdottoEntity();
        prodottoDue.setNome("Prodotto Due");
        prodottoDue.setPrezzo(2.2);
        prodottoDue.setCodice("002");
        prodottoDue.setDescrizione("Prodotto Due");
        prodottoDue.setDisponibile(true);
        prodottoRepository.save(prodottoDue);
        prodottoOrdineList.add(prodottoDue);

        List<ProdottoOrdineRequest> prodottiOrdine = new ArrayList<>();

        ProdottoOrdineRequest prodottoUnoRequest = new ProdottoOrdineRequest();
        prodottoUnoRequest.setProdottoId(prodottoUno.getId());
        prodottoUnoRequest.setQuantita(5);
        prodottiOrdine.add(prodottoUnoRequest);

        ProdottoOrdineRequest prodottoDueRequest = new ProdottoOrdineRequest();
        prodottoDueRequest.setProdottoId(prodottoDue.getId());
        prodottoDueRequest.setQuantita(3);
        prodottiOrdine.add(prodottoDueRequest);

        CreateOrdineRequest request = new CreateOrdineRequest(
            cliente.getId(),
            prodottiOrdine
        );

        TestRestTemplate authenticatedTemplate = testRestTemplate.withBasicAuth(username, password);

        ResponseEntity<CreateOrdineResponseDTO> ordineResponseDTO = authenticatedTemplate.postForEntity("/api/user/ordini", request, CreateOrdineResponseDTO.class);
        assertTrue(ordineResponseDTO.getStatusCode().is2xxSuccessful());
        assertNotNull(ordineResponseDTO.getBody());
        OrdineEntity ordine = ordineRepository.findByCodiceOrdineWithRighe(ordineResponseDTO.getBody().getCodiceOrdine())
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(2,ordine.getRigaOrdine().size());

        OrdineDocument ordineDocument = repository.findAll()
                .stream()
                .filter( p -> p.getCodiceOrdine().startsWith("ORD-2026"))
                .findFirst()
                .orElseThrow();

        assertNotNull(ordineDocument.getId());
    }

    @Test
    void testCreateCliente() {

        System.out.println("CLIENTE PRESENTE: " + clienteRepository.findByEmail("test.creazione@emil.it"));
        CreateClienteRequest request = new CreateClienteRequest();
        request.setCap("20025");
        request.setCitta("Legnano");
        request.setCognome("Blu");
        request.setEmail("test.creazione@emil.it");
        request.setNome("Ciano");
        request.setTelefono("3204517899");
        request.setIndirizzo("Via Foresta 7");

        TestRestTemplate authenticatedTemplate = testRestTemplate.withBasicAuth(username, password);

        ResponseEntity<CreateClienteResponseDTO> clienteResponseDTO = authenticatedTemplate.postForEntity("/api/user/clienti", request, CreateClienteResponseDTO.class);

        System.out.println("STATUS: " + clienteResponseDTO.getStatusCode());
        System.out.println("BODY: " + clienteResponseDTO.getBody());

        assertTrue(clienteResponseDTO.getStatusCode().is2xxSuccessful());
        assertNotNull(clienteResponseDTO.getBody());
        ClienteEntity cliente = clienteRepository.findByEmail("test.creazione@email.it")
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(request.getCognome(),cliente.getCognome());
    }

    @Test
    void testCreateProdotto() {
        System.out.println("PRODOTTO PRESENTE: " + prodottoRepository.findByCodice("009"));
        CreateProdottoRequest request = new CreateProdottoRequest();
        request.setNome("Marmellata di Lamponi");
        request.setDescrizione("Contiene olio di palma");
        request.setCodice("009");
        request.setDisponibile(true);
        request.setPrezzo(1.1);

        TestRestTemplate authenticatedTemplate =
                testRestTemplate.withBasicAuth(username, password);

        ResponseEntity<CreateProdottoResponseDTO> prodottoResponseDTO = authenticatedTemplate.postForEntity("/api/user/prodotti", request, CreateProdottoResponseDTO.class);

        System.out.println("STATUS: " + prodottoResponseDTO.getStatusCode());
        System.out.println("BODY: " + prodottoResponseDTO.getBody());

        assertTrue(prodottoResponseDTO.getStatusCode().is2xxSuccessful());
        assertNotNull(prodottoResponseDTO.getBody());
        ProdottoEntity prodotto = prodottoRepository.findByCodice("009")
                .stream()
                .findFirst()
                .orElseThrow();

        assertEquals(request.getCodice(),prodotto.getCodice());
    }

    @Test
    void testRetrieveOrdine() {

        ClienteEntity cliente = new ClienteEntity();
        cliente.setCap("20025");
        cliente.setCitta("Legnano");
        cliente.setCognome("Blu");
        cliente.setEmail("sciocca.ragazza@emil.it");
        cliente.setNome("Ciano");
        cliente.setTelefono("3204517899");
        cliente.setIndirizzo("Via Foresta 7");
        cliente = clienteRepository.save(cliente);

        List<ProdottoEntity> prodottoOrdineList = new ArrayList<ProdottoEntity>();
        ProdottoEntity prodottoUno = new ProdottoEntity();
        prodottoUno.setNome("Prodotto Uno");
        prodottoUno.setPrezzo(1.1);
        prodottoUno.setCodice("001");
        prodottoUno.setDescrizione("Prodotto Uno");
        prodottoUno.setDisponibile(true);

        prodottoRepository.save(prodottoUno);
        prodottoOrdineList.add(prodottoUno);

        ProdottoEntity prodottoDue = new ProdottoEntity();
        prodottoDue.setNome("Prodotto Due");
        prodottoDue.setPrezzo(2.2);
        prodottoDue.setCodice("002");
        prodottoDue.setDescrizione("Prodotto Due");
        prodottoDue.setDisponibile(true);
        prodottoRepository.save(prodottoDue);
        prodottoOrdineList.add(prodottoDue);

        List<ProdottoOrdineRequest> prodottiOrdine = new ArrayList<>();

        ProdottoOrdineRequest prodottoUnoRequest = new ProdottoOrdineRequest();
        prodottoUnoRequest.setProdottoId(prodottoUno.getId());
        prodottoUnoRequest.setQuantita(5);
        prodottiOrdine.add(prodottoUnoRequest);

        ProdottoOrdineRequest prodottoDueRequest = new ProdottoOrdineRequest();
        prodottoDueRequest.setProdottoId(prodottoDue.getId());
        prodottoDueRequest.setQuantita(3);
        prodottiOrdine.add(prodottoDueRequest);

        CreateOrdineRequest request = new CreateOrdineRequest(
                cliente.getId(),
                prodottiOrdine
        );

        TestRestTemplate authenticatedTemplate = testRestTemplate.withBasicAuth(username, password);

        ResponseEntity<CreateOrdineResponseDTO> ordineResponseDTO = authenticatedTemplate.postForEntity("/api/user/ordini", request, CreateOrdineResponseDTO.class);

        assertTrue(ordineResponseDTO.getStatusCode().is2xxSuccessful());
        assertNotNull(ordineResponseDTO.getBody());

        Long idOrdine = ordineResponseDTO.getBody().getId();
        ResponseEntity<GetOrdineResponse> response = authenticatedTemplate.getForEntity("/api/user/ordini/"+idOrdine, GetOrdineResponse.class);

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertNotNull(response.getBody());

        GetOrdineResponse ordine = response.getBody();

        assertEquals(idOrdine, ordine.getId());

        assertNotNull(ordine.getCliente());
        assertNotNull(ordine.getProdotti());
        assertNotNull(ordine.getTotale());
        assertEquals(12.1, ordine.getTotale()); //(1.1*5)+(2.2*3)
        assertEquals(2, ordine.getProdotti().size());
    }

    @Test
    void retrieveStoricoMongoDb() {

        ClienteEntity cliente = new ClienteEntity();
        cliente.setCap("20025");
        cliente.setCitta("Legnano");
        cliente.setCognome("Blu");
        cliente.setEmail("sciocca.ragazza@emil.it");
        cliente.setNome("Ciano");
        cliente.setTelefono("3204517899");
        cliente.setIndirizzo("Via Foresta 7");
        cliente = clienteRepository.save(cliente);

        List<ProdottoEntity> prodottoOrdineList = new ArrayList<ProdottoEntity>();
        ProdottoEntity prodottoUno = new ProdottoEntity();
        prodottoUno.setNome("Prodotto Uno");
        prodottoUno.setPrezzo(1.1);
        prodottoUno.setCodice("001");
        prodottoUno.setDescrizione("Prodotto Uno");
        prodottoUno.setDisponibile(true);

        prodottoRepository.save(prodottoUno);
        prodottoOrdineList.add(prodottoUno);

        ProdottoEntity prodottoDue = new ProdottoEntity();
        prodottoDue.setNome("Prodotto Due");
        prodottoDue.setPrezzo(2.2);
        prodottoDue.setCodice("002");
        prodottoDue.setDescrizione("Prodotto Due");
        prodottoDue.setDisponibile(true);
        prodottoRepository.save(prodottoDue);
        prodottoOrdineList.add(prodottoDue);

        List<ProdottoOrdineRequest> prodottiOrdine = new ArrayList<>();

        ProdottoOrdineRequest prodottoUnoRequest = new ProdottoOrdineRequest();
        prodottoUnoRequest.setProdottoId(prodottoUno.getId());
        prodottoUnoRequest.setQuantita(5);
        prodottiOrdine.add(prodottoUnoRequest);

        ProdottoOrdineRequest prodottoDueRequest = new ProdottoOrdineRequest();
        prodottoDueRequest.setProdottoId(prodottoDue.getId());
        prodottoDueRequest.setQuantita(3);
        prodottiOrdine.add(prodottoDueRequest);

        CreateOrdineRequest request = new CreateOrdineRequest(
                cliente.getId(),
                prodottiOrdine
        );

        TestRestTemplate authenticatedTemplate = testRestTemplate.withBasicAuth(username, password);

        ResponseEntity<CreateOrdineResponseDTO> ordineResponseDTO = authenticatedTemplate.postForEntity("/api/user/ordini", request, CreateOrdineResponseDTO.class);

        assertTrue(ordineResponseDTO.getStatusCode().is2xxSuccessful());
        assertNotNull(ordineResponseDTO.getBody());

        Long idOrdine = ordineResponseDTO.getBody().getId();

        ResponseEntity<List<DocumentOrdineResponse>> documentsResponseDTO =
                authenticatedTemplate.exchange(
                        "/api/user/ordini/" + idOrdine + "/storico",
                        HttpMethod.GET,
                        null,
                        new ParameterizedTypeReference<List<DocumentOrdineResponse>>() {}
                );

        assertTrue(documentsResponseDTO.getStatusCode().is2xxSuccessful());
        assertNotNull(documentsResponseDTO.getBody());
        assertEquals(1,documentsResponseDTO.getBody().size());
        assertEquals("ORD-2026-0000",documentsResponseDTO.getBody().getFirst().codiceOrdine());
        assertEquals("patrizia",documentsResponseDTO.getBody().getFirst().username());
        assertEquals(Stato.RICEVUTO.name(),documentsResponseDTO.getBody().getFirst().statoNuovo());
        assertEquals(StatoDocument.CREAZIONE.name(),documentsResponseDTO.getBody().getFirst().operazione());
    }
}