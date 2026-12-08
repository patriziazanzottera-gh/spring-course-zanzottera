package com.example.spring_course;

import com.example.spring_course.service.VerificaCapService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class VerificaCapTest {

    @InjectMocks
    private VerificaCapService verificaCapService;

    @Test
    public void verificaCap() {
        verificaCapService.verificaCap("");

    }
}
