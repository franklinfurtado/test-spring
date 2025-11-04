package com.catequese;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Teste básico de inicialização da aplicação.
 * 
 * @author Sistema Catequese
 */
@SpringBootTest
@ActiveProfiles("test")
class ApplicationTest {

    @Test
    void contextLoads() {
        // Este teste verifica se o contexto Spring carrega corretamente
        // Se chegou até aqui, significa que todas as dependências foram resolvidas
    }
}