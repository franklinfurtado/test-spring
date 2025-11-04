package com.catequese;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Aplicação principal do Sistema de Gestão de Catequese.
 * 
 * @author Sistema Catequese
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
public class GestaoCategueseApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestaoCategueseApplication.class, args);
    }
}