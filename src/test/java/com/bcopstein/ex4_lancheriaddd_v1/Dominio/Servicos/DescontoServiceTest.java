package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.DescontoFidelidade;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.DescontoPorVolume;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.RegraDesconto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.SemDesconto;

/*
 * Casos de teste do servico de descontos
 *
 * CT01 Politica corrente SEM_DESCONTO -> 0
 * CT02 Politica corrente POR_VOLUME, 5 x margherita (20000) -> 1000
 * CT03 Politica corrente FIDELIDADE, 4 pedidos anteriores, 1 x calabresa (5500) -> 385
 * CT04 Desconto com centavos fracionarios e arredondado: FIDELIDADE, 1 x margherita (4000 * 7% = 280) e
 *      3 x calabresa (16500 * 7% = 1155) -> valores inteiros
 * CT05 Nenhuma politica corrente -> 0
 * CT06 Politica corrente sem estrategia implementada -> IllegalStateException
 * CT07 Troca de politica em tempo de execucao muda o resultado (SEM_DESCONTO -> POR_VOLUME)
 */
class DescontoServiceTest {

    private Fixtures.PedidosEmMemoria pedidos = new Fixtures.PedidosEmMemoria();

    private DescontoService servico(Fixtures.PoliticasEmMemoria politicas) {
        List<RegraDesconto> regras = List.of(new SemDesconto(), new DescontoFidelidade(pedidos), new DescontoPorVolume());
        return new DescontoService(politicas, regras);
    }

    @Test
    void ct01SemDesconto() {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 5));
        assertEquals(0.0, servico(new Fixtures.PoliticasEmMemoria("SEM_DESCONTO")).calculaDesconto(pedido), 0.001);
    }

    @Test
    void ct02PorVolume() {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 5));
        assertEquals(1000.0, servico(new Fixtures.PoliticasEmMemoria("POR_VOLUME")).calculaDesconto(pedido), 0.001);
    }

    @Test
    void ct03Fidelidade() {
        pedidos.pedidosAnteriores = 4;
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaCalabresa(), 1));
        assertEquals(385.0, servico(new Fixtures.PoliticasEmMemoria("FIDELIDADE")).calculaDesconto(pedido), 0.001);
    }

    @Test
    void ct04DescontoSempreEmCentavosInteiros() {
        pedidos.pedidosAnteriores = 4;
        DescontoService servico = servico(new Fixtures.PoliticasEmMemoria("FIDELIDADE"));
        double d1 = servico.calculaDesconto(Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 1)));
        double d2 = servico.calculaDesconto(Fixtures.pedido(new ItemPedido(Fixtures.pizzaCalabresa(), 3)));
        assertEquals(280.0, d1, 0.0);
        assertEquals(1155.0, d2, 0.0);
    }

    @Test
    void ct05SemPoliticaCorrente() {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 5));
        assertEquals(0.0, servico(new Fixtures.PoliticasEmMemoria(null)).calculaDesconto(pedido), 0.001);
    }

    @Test
    void ct06PoliticaSemImplementacao() {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 1));
        DescontoService servico = servico(new Fixtures.PoliticasEmMemoria("PromocaoVerao"));
        assertThrows(IllegalStateException.class, () -> servico.calculaDesconto(pedido));
    }

    @Test
    void ct07TrocaDePolitica() {
        Fixtures.PoliticasEmMemoria politicas = new Fixtures.PoliticasEmMemoria("SEM_DESCONTO");
        DescontoService servico = servico(politicas);
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 5));
        assertEquals(0.0, servico.calculaDesconto(pedido), 0.001);
        servico.definirPoliticaCorrente("POR_VOLUME");
        assertEquals(1000.0, servico.calculaDesconto(pedido), 0.001);
    }
}
