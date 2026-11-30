package com.bcopstein.ex4_lancheriaddd_v1;

import static org.hamcrest.Matchers.hasItem;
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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import com.jayway.jsonpath.JsonPath;

/*
 * CT01 UC6: falta de estoque marca produto indisponivel no UC5; reposicao do
 * administrador restaura o produto e um novo pedido pode ser aprovado.
 * CT02 UC9: pagamento exige cliente autenticado; historia persiste NOVO,
 * APROVADO e as etapas seguintes com data/hora; outro cliente nao a consulta.
 */
@SpringBootTest(properties =
    "spring.datasource.url=jdbc:h2:mem:fluxos_${random.uuid};DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE")
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class FluxosCorrigidosIntegrationTest {
    @Autowired MockMvc mvc;

    private static String basic(String email) {
        return "Basic " + Base64.getEncoder().encodeToString(
            (email + ":adminpass").getBytes(StandardCharsets.UTF_8));
    }
    private static final String CLIENTE = basic("huguinho.pato@email.com");
    private static final String OUTRO = basic("zezinho.pato@email.com");
    private static final String ADMIN = basic("tio_patas@telepizza.com");

    @Test void reposicaoRestauraDisponibilidade() throws Exception {
        mvc.perform(post("/pedidos").header(HttpHeaders.AUTHORIZATION, CLIENTE)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"itens\":[{\"produtoId\":1,\"quantidade\":31}]}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("NEGADO"));
        mvc.perform(get("/cardapio/corrente").header(HttpHeaders.AUTHORIZATION, CLIENTE))
            .andExpect(jsonPath("$.itens[?(@.id == 1)].disponivel", hasItem(false)));
        mvc.perform(post("/estoque/ingredientes/1/reposicao")
            .header(HttpHeaders.AUTHORIZATION, ADMIN).contentType(MediaType.APPLICATION_JSON)
            .content("{\"quantidade\":1}"))
            .andExpect(status().isOk());
        mvc.perform(get("/cardapio/corrente").header(HttpHeaders.AUTHORIZATION, CLIENTE))
            .andExpect(jsonPath("$.itens[?(@.id == 1)].disponivel", hasItem(true)));
        mvc.perform(post("/pedidos").header(HttpHeaders.AUTHORIZATION, CLIENTE)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"itens\":[{\"produtoId\":1,\"quantidade\":1}]}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APROVADO"));
    }

    @Test void pagamentoProtegidoEHistoricoPersistido() throws Exception {
        String corpo = mvc.perform(post("/pedidos").header(HttpHeaders.AUTHORIZATION, CLIENTE)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"itens\":[{\"produtoId\":1,\"quantidade\":1}]}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(corpo, "$.id")).longValue();
        mvc.perform(post("/pedidos/" + id + "/pagamento"))
            .andExpect(status().isUnauthorized());
        mvc.perform(post("/pedidos/" + id + "/pagamento").header(HttpHeaders.AUTHORIZATION, CLIENTE))
            .andExpect(status().isOk());
        mvc.perform(get("/pedidos/" + id + "/historico").header(HttpHeaders.AUTHORIZATION, OUTRO))
            .andExpect(status().isNotFound());
        mvc.perform(get("/pedidos/" + id + "/historico").header(HttpHeaders.AUTHORIZATION, CLIENTE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].status", hasItem("NOVO")))
            .andExpect(jsonPath("$[*].status", hasItem("APROVADO")))
            .andExpect(jsonPath("$[*].status", hasItem("PAGO")))
            .andExpect(jsonPath("$[0].dataHora").exists());
    }
}
