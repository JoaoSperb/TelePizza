package com.bcopstein.ex4_lancheriaddd_v1;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

/*
 * UC12 - entrar no sistema via HTTP Basic:
 * CT01 Cliente com senha correta recebe email e perfil CLIENTE (sem senha no corpo).
 * CT02 Administrador com senha correta recebe perfil ADMINISTRADOR.
 * CT03 Senha errada retorna 401.
 * CT04 Sem credenciais retorna 401.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:uc12_${random.uuid};DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@AutoConfigureMockMvc
class EntrarSistemaIntegrationTest {
    @Autowired private MockMvc mvc;

    private static String basic(String email, String senha) {
        String credenciais = email + ":" + senha;
        return "Basic " + Base64.getEncoder().encodeToString(credenciais.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void ct01ClienteEntra() throws Exception {
        mvc.perform(post("/auth/login").header(HttpHeaders.AUTHORIZATION,
            basic("huguinho.pato@email.com", "adminpass")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("huguinho.pato@email.com"))
            .andExpect(jsonPath("$.perfil").value("CLIENTE"))
            .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void ct02AdministradorEntra() throws Exception {
        mvc.perform(post("/auth/login").header(HttpHeaders.AUTHORIZATION,
            basic("tio_patas@telepizza.com", "adminpass")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.perfil").value("ADMINISTRADOR"));
    }

    @Test
    void ct03SenhaErrada() throws Exception {
        mvc.perform(post("/auth/login").header(HttpHeaders.AUTHORIZATION,
            basic("huguinho.pato@email.com", "senha-errada")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ct04SemCredenciais() throws Exception {
        mvc.perform(post("/auth/login")).andExpect(status().isUnauthorized());
    }
}
