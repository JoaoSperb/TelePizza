package com.bcopstein.ex4_lancheriaddd_v1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
 * Casos de teste de integracao do UC8 - Cancelar pedido (DELETE /pedidos/{id})
 * Cada teste comeca com um banco novo (30 porcoes de cada ingrediente). O pedido cancelado e
 * criado pelo POST /pedidos do UC6 com 2 x calabresa (consome 2 discos de pizza).
 *
 * CT01 Dono cancela pedido APROVADO -> 200; pedido e itens apagados; disco de pizza volta de 28 para 30
 * CT02 Depois de cancelado, a consulta de status (UC7) responde 404
 * CT03 Pedido PAGO -> 409; pedido continua no banco e estoque continua 28
 * CT04 Outro cliente (Luizinho) tenta cancelar -> 404; pedido continua no banco
 * CT05 Id inexistente -> 404
 * CT06 Sem autenticacao -> 401
 * CT07 Administrador -> 403
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:pizzadb_uc8_${random.uuid};DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CancelarPedidoIntegrationTest {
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

    private long criaPedidoDoHuguinho() throws Exception {
        String corpo = mockMvc.perform(post("/pedidos")
                .header(HttpHeaders.AUTHORIZATION, HUGUINHO)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"itens\":[{\"produtoId\":1,\"quantidade\":2}]}"))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(corpo, "$.id")).longValue();
    }

    private int discosEmEstoque() {
        return jdbcTemplate.queryForObject(
            "SELECT quantidade FROM itensEstoque WHERE ingrediente_id = 1", Integer.class);
    }

    private int pedidosNoBanco() {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pedidos", Integer.class);
    }

    @Test
    void ct01ct02CancelaDevolveEstoqueEApaga() throws Exception {
        long id = criaPedidoDoHuguinho();
        assertEquals(28, discosEmEstoque());

        mockMvc.perform(delete("/pedidos/" + id).header(HttpHeaders.AUTHORIZATION, HUGUINHO))
            .andExpect(status().isOk());

        assertEquals(30, discosEmEstoque());
        assertEquals(0, pedidosNoBanco());
        assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM itens_pedido", Integer.class));

        mockMvc.perform(get("/pedidos/" + id + "/status").header(HttpHeaders.AUTHORIZATION, HUGUINHO))
            .andExpect(status().isNotFound());
    }

    @Test
    void ct03PedidoPagoNaoCancela() throws Exception {
        long id = criaPedidoDoHuguinho();
        jdbcTemplate.update("UPDATE pedidos SET status = 'PAGO' WHERE id = ?", id);

        mockMvc.perform(delete("/pedidos/" + id).header(HttpHeaders.AUTHORIZATION, HUGUINHO))
            .andExpect(status().isConflict());

        assertEquals(1, pedidosNoBanco());
        assertEquals(28, discosEmEstoque());
    }

    @Test
    void ct04OutroClienteNaoCancela() throws Exception {
        long id = criaPedidoDoHuguinho();
        mockMvc.perform(delete("/pedidos/" + id).header(HttpHeaders.AUTHORIZATION, LUIZINHO))
            .andExpect(status().isNotFound());
        assertEquals(1, pedidosNoBanco());
    }

    @Test
    void ct05PedidoInexistente() throws Exception {
        mockMvc.perform(delete("/pedidos/999").header(HttpHeaders.AUTHORIZATION, HUGUINHO))
            .andExpect(status().isNotFound());
    }

    @Test
    void ct06SemAutenticacao() throws Exception {
        mockMvc.perform(delete("/pedidos/1"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ct07AdministradorNaoCancela() throws Exception {
        mockMvc.perform(delete("/pedidos/1").header(HttpHeaders.AUTHORIZATION, ADMIN))
            .andExpect(status().isForbidden());
    }
}
