package com.example.spring_course.config;

import com.example.spring_course.service.OrdineMongoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("ordineSecurity")
@RequiredArgsConstructor
public class OrdineSecurity {

    private final OrdineMongoService service;

    public boolean isOwner(Long id, Authentication authentication) {
        String username = authentication.getName();

        return service.isOwner(id, username);
    }
}