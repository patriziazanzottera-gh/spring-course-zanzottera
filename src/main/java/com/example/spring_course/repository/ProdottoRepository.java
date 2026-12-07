package com.example.spring_course.repository;

import com.example.spring_course.repository.model.OrdineCountProjection;
import com.example.spring_course.repository.model.ProdottoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProdottoRepository extends JpaRepository<ProdottoEntity, Long> {

    Optional<ProdottoEntity> findByCodice(String codice);

    @Query(value = """
                SELECT p.*
                FROM prodotto p
                WHERE p.id=:id and p.disponibile=true
                """, nativeQuery = true)
    Optional<ProdottoEntity> findByAvalaibleId(Long id);
}

