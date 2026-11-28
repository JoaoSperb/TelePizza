package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Fixtures;

/*
 * Casos de teste das estrategias de desconto (valores em centavos)
 *
 * CT01 SemDesconto: qualquer pedido -> desconto 0
 * CT02 Fidelidade, cliente com 4 pedidos nos ultimos 20 dias (mais de 3)
 *      pedido 2 x calabresa (11000) -> desconto 7% = 770
 * CT03 Fidelidade, cliente com exatamente 3 pedidos (limite, "mais de 3" nao vale) -> 0
 * CT04 Fidelidade, cliente sem pedidos -> 0
 * CT05 PorVolume, 5 unidades (limite inferior) 5 x margherita (20000) -> 5% = 1000
 * CT06 PorVolume, 4 unidades 2 x calabresa + 2 x margherita (19000) -> 0
 * CT07 PorVolume, unidades somadas entre itens diferentes 3 x calabresa + 2 x margherita (24500) -> 1225
 */
class RegrasDescontoTest {

    @Test
    void ct01SemDescontoRetornaZero() {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaCalabresa(), 10));
        assertEquals(0.0, new SemDesconto().calcula(pedido), 0.001);
    }

    @Test
    void ct02FidelidadeComMaisDeTresPedidosDaSeteProcento() {
        Fixtures.PedidosEmMemoria pedidos = new Fixtures.PedidosEmMemoria();
        pedidos.pedidosAnteriores = 4;
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaCalabresa(), 2));
        assertEquals(770.0, new DescontoFidelidade(pedidos).calcula(pedido), 0.001);
    }

    @Test
    void ct03FidelidadeComExatamenteTresPedidosNaoDaDesconto() {
        Fixtures.PedidosEmMemoria pedidos = new Fixtures.PedidosEmMemoria();
        pedidos.pedidosAnteriores = 3;
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaCalabresa(), 2));
        assertEquals(0.0, new DescontoFidelidade(pedidos).calcula(pedido), 0.001);
    }

    @Test
    void ct04FidelidadeSemPedidosNaoDaDesconto() {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaCalabresa(), 2));
        assertEquals(0.0, new DescontoFidelidade(new Fixtures.PedidosEmMemoria()).calcula(pedido), 0.001);
    }

    @Test
    void ct05PorVolumeComCincoUnidadesDaCincoProcento() {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 5));
        assertEquals(1000.0, new DescontoPorVolume().calcula(pedido), 0.001);
    }

    @Test
    void ct06PorVolumeComQuatroUnidadesNaoDaDesconto() {
        Pedido pedido = Fixtures.pedido(
            new ItemPedido(Fixtures.pizzaCalabresa(), 2),
            new ItemPedido(Fixtures.pizzaMargherita(), 2));
        assertEquals(0.0, new DescontoPorVolume().calcula(pedido), 0.001);
    }

    @Test
    void ct07PorVolumeSomaUnidadesDeItensDiferentes() {
        Pedido pedido = Fixtures.pedido(
            new ItemPedido(Fixtures.pizzaCalabresa(), 3),
            new ItemPedido(Fixtures.pizzaMargherita(), 2));
        assertEquals(1225.0, new DescontoPorVolume().calcula(pedido), 0.001);
    }
}
