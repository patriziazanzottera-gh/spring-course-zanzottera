package com.example.spring_course.repository;

import com.example.spring_course.repository.model.OrdineDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface OrdineMongoRepository extends MongoRepository<OrdineDocument, String> {

    List<OrdineDocument> findByOrdineId(Long ordineId);

    List<OrdineDocument> findByOrdineIdAndUsername(Long ordineId, String username);
}