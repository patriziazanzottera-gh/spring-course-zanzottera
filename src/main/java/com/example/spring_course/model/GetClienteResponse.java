package com.example.spring_course.model;

import com.example.spring_course.repository.model.ClienteEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class GetClienteResponse {

    private Long id;
    private String nome;
    private String cognome;
    private String email;
    private String telefono;
    private String indirizzo;
    private String citta;
    private String cap;

    public GetClienteResponse(ClienteEntity clienteEntity) {
        this.id = clienteEntity.getId();
        this.nome = clienteEntity.getNome();
        this.cognome = clienteEntity.getCognome();
        this.email = clienteEntity.getEmail();
        this.indirizzo = clienteEntity.getIndirizzo();
        this.telefono = clienteEntity.getTelefono();
        this.citta = clienteEntity.getCitta();
        this.cap = clienteEntity.getCap();
    }

}
