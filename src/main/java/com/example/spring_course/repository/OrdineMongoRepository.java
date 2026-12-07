package com.example.spring_course.repository;

import com.example.spring_course.repository.model.OrdineDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrdineMongoRepository extends MongoRepository<OrdineDocument, String> {


}