package com.bcopstein.ex4_lancheriaddd_v1;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/*
 * Casos de teste de integracao do UC7 - Solicitar status de pedido (GET /pedidos/{id}/status)
 * Cada teste comeca com um banco novo; o pedido consultado e criado pelo POST /pedidos do UC6.
 *
 * CT01 Dono consulta pedido recem-aprovado -> 200, {"id": <id>, "status": "APROVADO"}
 * CT02 Status alterado no banco (ex.: PREPARACAO, como fara a cozinha no UC9) -> consulta reflete a mudanca
 * CT03 Outro cliente (Luizinho) consulta o pedido do Huguinho -> 404
 * CT04 Id inexistente -> 404
 * CT05 Sem autenticacao -> 401
 * CT06 Administrador -> 403
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:pizzadb_uc7_${random.uuid};DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class StatusPedidoIntegrationTest {
    private static final String HUGUINHO = basic("huguinho.pato@email.com", "adminpass");
    private static final String LUIZINHO = basic("zezinho.pato@email.com", "adminpass");
    private static final String ADMIN = basic("tio_patas@telepizza.com", "adminpass");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static String basic(String usuario, String senha) {
        String token = usuario + ":" + senha;
        return "Basic " + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    // Submete um pedido do Huguinho e devolve o id gerado
    private long criaPedidoDoHuguinho() throws Exception {
        String corpo = mockMvc.perform(post("/pedidos")
                .header(HttpHeaders.AUTHORIZATION, HUGUINHO)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"itens\":[{\"produtoId\":1,\"quantidade\":1}]}"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(corpo, "$.id")).longValue();
    }

    @Test
    void ct01DonoConsultaPedidoAprovado() throws Exception {
        long id = criaPedidoDoHuguinho();
        mockMvc.perform(get("/pedidos/" + id + "/status").header(HttpHeaders.AUTHORIZATION, HUGUINHO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.status").value("APROVADO"));
    }

    @Test
    void ct02ConsultaRefleteMudancaDeStatus() throws Exception {
        long id = criaPedidoDoHuguinho();
        jdbcTemplate.update("UPDATE pedidos SET status = 'PREPARACAO' WHERE id = ?", id);
        mockMvc.perform(get("/pedidos/" + id + "/status").header(HttpHeaders.AUTHORIZATION, HUGUINHO))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("PREPARACAO"));
    }

    @Test
    void ct03OutroClienteNaoEnxergaPedido() throws Exception {
        long id = criaPedidoDoHuguinho();
        mockMvc.perform(get("/pedidos/" + id + "/status").header(HttpHeaders.AUTHORIZATION, LUIZINHO))
            .andExpect(status().isNotFound());
    }

    @Test
    void ct04PedidoInexistente() throws Exception {
        mockMvc.perform(get("/pedidos/999/status").header(HttpHeaders.AUTHORIZATION, HUGUINHO))
            .andExpect(status().isNotFound());
    }

    @Test
    void ct05SemAutenticacao() throws Exception {
        mockMvc.perform(get("/pedidos/1/status"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ct06AdministradorNaoConsulta() throws Exception {
        mockMvc.perform(get("/pedidos/1/status").header(HttpHeaders.AUTHORIZATION, ADMIN))
            .andExpect(status().isForbidden());
    }
}
