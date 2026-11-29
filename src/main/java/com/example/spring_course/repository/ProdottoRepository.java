package com.example.spring_course.repository;

import com.example.spring_course.repository.model.ProdottoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProdottoRepository extends JpaRepository<ProdottoEntity, Long> {

    Optional<ProdottoEntity> findByCodice(String codice);

}

