package com.bcopstein.ex4_lancheriaddd_v1;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

/*
 * Casos de teste de integracao do UC6 - Submeter pedido para aprovacao (POST /pedidos)
 * Banco H2 com os dados de data.sql (30 porcoes de cada ingrediente, politica SEM_DESCONTO,
 * imposto LEI-1-2026). Cada teste recria o contexto (banco novo, nome aleatorio) para comecar
 * com o estoque cheio.
 *
 * CT01 Cliente autenticado, 2 x calabresa (5500) + 1 x margherita (4000)
 *      -> 200, APROVADO, id gerado, valor 15000, desconto 0, impostos 1500, valorCobrado 16500
 * CT02 Apos CT01 o estoque de "Disco de pizza" cai de 30 para 27 e o pedido fica gravado
 * CT03 Sem endereco no corpo -> usa o endereco do cadastro ("Rua das Flores, 100")
 * CT04 31 x margherita -> 200, NEGADO, margherita em itensIndisponiveis, produto marcado indisponivel
 * CT05 Depois de CT04 a margherita continua negada mesmo pedindo 1 unidade
 * CT06 POR_VOLUME definida pelo administrador, 5 x margherita (20000) -> desconto 1000, impostos 2000,
 *      valorCobrado 21000
 * CT07 Produto fora do cardapio corrente (id 99) -> 400
 * CT08 Quantidade zero -> 400
 * CT09 Lista de itens vazia -> 400
 * CT10 Sem autenticacao -> 401
 * CT11 Administrador (nao e cliente) -> 403
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:pizzadb_uc6_${random.uuid};DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class SubmeterPedidoIntegrationTest {
    private static final String CLIENTE = basic("huguinho.pato@email.com", "adminpass");
    private static final String ADMIN = basic("tio_patas@telepizza.com", "adminpass");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static String basic(String usuario, String senha) {
        String token = usuario + ":" + senha;
        return "Basic " + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    private org.springframework.test.web.servlet.ResultActions submete(String auth, String corpo) throws Exception {
        var req = post("/pedidos").contentType(MediaType.APPLICATION_JSON).content(corpo);
        if (auth != null)
            req = req.header(HttpHeaders.AUTHORIZATION, auth);
        return mockMvc.perform(req);
    }

    private int estoqueDoIngrediente(long id) {
        return jdbcTemplate.queryForObject(
            "SELECT quantidade FROM itensEstoque WHERE ingrediente_id = ?", Integer.class, id);
    }

    @Test
    void ct01ct02AprovaCalculaEDaBaixa() throws Exception {
        submete(CLIENTE, """
                {"itens":[{"produtoId":1,"quantidade":2},{"produtoId":3,"quantidade":1}],
                 "enderecoEntrega":"Av. Ipiranga, 6681"}
                """)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APROVADO"))
            .andExpect(jsonPath("$.id").value(notNullValue()))
            .andExpect(jsonPath("$.enderecoEntrega").value("Av. Ipiranga, 6681"))
            .andExpect(jsonPath("$.itens", hasSize(2)))
            .andExpect(jsonPath("$.valor").value(15000.0))
            .andExpect(jsonPath("$.desconto").value(0.0))
            .andExpect(jsonPath("$.impostos").value(1500.0))
            .andExpect(jsonPath("$.valorCobrado").value(16500.0))
            .andExpect(jsonPath("$.itensIndisponiveis", hasSize(0)));

        assertEquals(27, estoqueDoIngrediente(1));
        assertEquals(1, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pedidos", Integer.class));
        assertEquals(2, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM itens_pedido", Integer.class));
    }

    @Test
    void ct03UsaEnderecoDoCadastro() throws Exception {
        submete(CLIENTE, """
                {"itens":[{"produtoId":3,"quantidade":1}]}
                """)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.enderecoEntrega").value("Rua das Flores, 100"));
    }

    @Test
    void ct04ct05NegaPorFaltaDeEstoque() throws Exception {
        submete(CLIENTE, """
                {"itens":[{"produtoId":3,"quantidade":31}]}
                """)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("NEGADO"))
            .andExpect(jsonPath("$.id").value(nullValue()))
            .andExpect(jsonPath("$.itensIndisponiveis", hasSize(1)))
            .andExpect(jsonPath("$.itensIndisponiveis[0].produtoId").value(3));

        assertEquals(30, estoqueDoIngrediente(1));
        assertEquals(Boolean.FALSE, jdbcTemplate.queryForObject(
            "SELECT disponivel FROM produtos WHERE id = 3", Boolean.class));

        submete(CLIENTE, """
                {"itens":[{"produtoId":3,"quantidade":1}]}
                """)
            .andExpect(jsonPath("$.status").value("NEGADO"));
    }

    @Test
    void ct06AplicaPoliticaPorVolume() throws Exception {
        mockMvc.perform(put("/descontos/corrente/POR_VOLUME").header(HttpHeaders.AUTHORIZATION, ADMIN))
            .andExpect(status().isOk());

        submete(CLIENTE, """
                {"itens":[{"produtoId":3,"quantidade":5}]}
                """)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.valor").value(20000.0))
            .andExpect(jsonPath("$.desconto").value(1000.0))
            .andExpect(jsonPath("$.impostos").value(2000.0))
            .andExpect(jsonPath("$.valorCobrado").value(21000.0));
    }

    @Test
    void ct07ProdutoForaDoCardapio() throws Exception {
        submete(CLIENTE, """
                {"itens":[{"produtoId":99,"quantidade":1}]}
                """)
            .andExpect(status().isBadRequest());
    }

    @Test
    void ct08QuantidadeZero() throws Exception {
        submete(CLIENTE, """
                {"itens":[{"produtoId":1,"quantidade":0}]}
                """)
            .andExpect(status().isBadRequest());
    }

    @Test
    void ct09SemItens() throws Exception {
        submete(CLIENTE, """
                {"itens":[]}
                """)
            .andExpect(status().isBadRequest());
    }

    @Test
    void ct10SemAutenticacao() throws Exception {
        submete(null, """
                {"itens":[{"produtoId":1,"quantidade":1}]}
                """)
            .andExpect(status().isUnauthorized());
    }

    @Test
    void ct11AdministradorNaoSubmetePedido() throws Exception {
        submete(ADMIN, """
                {"itens":[{"produtoId":1,"quantidade":1}]}
                """)
            .andExpect(status().isForbidden());
    }
}
