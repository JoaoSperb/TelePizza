package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.DescontoFidelidade;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.DescontoPorVolume;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.SemDesconto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoProgressivoLei2;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoUnicoLei1;

/*
 * Casos de teste unitarios de "Submeter Pedido Para Aprovacao" (regra de negocio do PedidoService)
 * Estoque inicial: 30 porcoes de cada ingrediente. Imposto: LEI-1-2026 (10%).
 *
 * CT01 Aprovado sem desconto: 2 x calabresa + 1 x margherita
 *      itens 15000, desconto 0, imposto 1500, cobrado 16500, status APROVADO, pedido salvo com id
 * CT02 Baixa no estoque: CT01 consome 3 discos, 3 molhos, 3 mussarelas e 2 calabresas
 * CT03 Aprovado com FIDELIDADE (4 pedidos anteriores): 2 x calabresa
 *      itens 11000, desconto 770, imposto 1100 (sobre os itens, sem o desconto), cobrado 11330
 * CT04 Negado por falta de estoque: 31 x margherita (so ha 30 discos)
 *      nao aprovado, margherita listada, marcada indisponivel, estoque intacto, nada salvo
 * CT05 Demanda somada entre itens: 20 x calabresa + 11 x margherita (31 discos) -> os dois negados
 * CT06 So o item que usa o ingrediente faltante e negado: calabresa = 0 porcoes,
 *      pedido 1 x calabresa + 1 x margherita -> so calabresa listada
 * CT07 Produto ja marcado indisponivel e negado mesmo com estoque
 * CT08 Limite: exatamente 30 x margherita (30 discos) -> aprovado e estoque de disco vai a 0
 * CT09 Pedido que nao esta NOVO -> IllegalStateException
 *
 * Casos de teste do UC7 - Solicitar status de pedido (recuperaPedidoDoCliente)
 * CT10 Dono do pedido consulta pedido aprovado -> retorna o pedido com status APROVADO
 * CT11 Outro cliente consulta o mesmo pedido -> PedidoNaoEncontradoException (nao revela que existe)
 * CT12 Id inexistente -> PedidoNaoEncontradoException
 *
 * Casos de teste do UC8 - Cancelar pedido (cancela)
 * CT13 Dono cancela pedido APROVADO de 2 x calabresa -> pedido removido e estoque volta a 30
 * CT14 Pedido PAGO -> PedidoNaoCancelavelException; pedido continua salvo e estoque nao muda
 * CT15 Pedido em PREPARACAO -> PedidoNaoCancelavelException
 * CT16 Outro cliente tenta cancelar -> PedidoNaoEncontradoException e pedido continua salvo
 * CT17 Cancelar duas vezes -> a segunda tentativa da PedidoNaoEncontradoException
 */
class PedidoServiceTest {

    private Fixtures.EstoqueEmMemoria estoque = new Fixtures.EstoqueEmMemoria().comTodos(30);
    private Fixtures.PedidosEmMemoria pedidos = new Fixtures.PedidosEmMemoria();
    private Fixtures.ProdutosEmMemoria produtos = new Fixtures.ProdutosEmMemoria();
    private Fixtures.PoliticasEmMemoria politicas = new Fixtures.PoliticasEmMemoria("SEM_DESCONTO");

    private PedidoService servico() {
        DescontoService descontos = new DescontoService(politicas,
            List.of(new SemDesconto(), new DescontoFidelidade(pedidos), new DescontoPorVolume()));
        ImpostoService impostos = new ImpostoService(
            List.of(new ImpostoUnicoLei1(), new ImpostoProgressivoLei2()), "LEI-1-2026");
        return new PedidoService(new EstoqueService(estoque, produtos), descontos, impostos, pedidos, produtos);
    }

    @Test
    void ct01AprovadoSemDesconto() {
        Pedido pedido = Fixtures.pedido(
            new ItemPedido(Fixtures.pizzaCalabresa(), 2),
            new ItemPedido(Fixtures.pizzaMargherita(), 1));
        ResultadoSubmissao r = servico().submete(pedido);
        assertTrue(r.aprovado());
        assertEquals(Pedido.Status.APROVADO, pedido.getStatus());
        assertEquals(15000.0, pedido.getValor(), 0.0);
        assertEquals(0.0, pedido.getDesconto(), 0.0);
        assertEquals(1500.0, pedido.getImpostos(), 0.0);
        assertEquals(16500.0, pedido.getValorCobrado(), 0.0);
        assertEquals(1, pedidos.salvos);
        assertEquals(101L, pedido.getId());
    }

    @Test
    void ct02BaixaNoEstoque() {
        servico().submete(Fixtures.pedido(
            new ItemPedido(Fixtures.pizzaCalabresa(), 2),
            new ItemPedido(Fixtures.pizzaMargherita(), 1)));
        assertEquals(27, estoque.quantidades.get(1L));
        assertEquals(27, estoque.quantidades.get(6L));
        assertEquals(27, estoque.quantidades.get(3L));
        assertEquals(28, estoque.quantidades.get(5L));
        assertEquals(30, estoque.quantidades.get(4L));
    }

    @Test
    void ct03AprovadoComFidelidade() {
        politicas.corrente = "FIDELIDADE";
        pedidos.pedidosAnteriores = 4;
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaCalabresa(), 2));
        servico().submete(pedido);
        assertEquals(11000.0, pedido.getValor(), 0.0);
        assertEquals(770.0, pedido.getDesconto(), 0.0);
        assertEquals(1100.0, pedido.getImpostos(), 0.0);
        assertEquals(11330.0, pedido.getValorCobrado(), 0.0);
    }

    @Test
    void ct04NegadoPorFaltaDeEstoque() {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 31));
        ResultadoSubmissao r = servico().submete(pedido);
        assertFalse(r.aprovado());
        assertEquals(1, r.itensIndisponiveis().size());
        assertEquals(3L, r.itensIndisponiveis().get(0).getId());
        assertTrue(produtos.indisponiveis.contains(3L));
        assertEquals(30, estoque.quantidades.get(1L));
        assertEquals(0, pedidos.salvos);
        assertEquals(Pedido.Status.NOVO, pedido.getStatus());
    }

    @Test
    void ct05DemandaSomadaEntreItens() {
        ResultadoSubmissao r = servico().submete(Fixtures.pedido(
            new ItemPedido(Fixtures.pizzaCalabresa(), 20),
            new ItemPedido(Fixtures.pizzaMargherita(), 11)));
        assertFalse(r.aprovado());
        assertEquals(2, r.itensIndisponiveis().size());
    }

    @Test
    void ct06SoItemComIngredienteFaltante() {
        estoque.quantidades.put(5L, 0);
        ResultadoSubmissao r = servico().submete(Fixtures.pedido(
            new ItemPedido(Fixtures.pizzaCalabresa(), 1),
            new ItemPedido(Fixtures.pizzaMargherita(), 1)));
        assertFalse(r.aprovado());
        assertEquals(1, r.itensIndisponiveis().size());
        assertEquals(1L, r.itensIndisponiveis().get(0).getId());
        assertFalse(produtos.indisponiveis.contains(3L));
    }

    @Test
    void ct07ProdutoJaIndisponivel() {
        produtos.indisponiveis.add(3L);
        ResultadoSubmissao r = servico().submete(Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 1)));
        assertFalse(r.aprovado());
        assertEquals(3L, r.itensIndisponiveis().get(0).getId());
    }

    @Test
    void ct08LimiteExatoDoEstoque() {
        ResultadoSubmissao r = servico().submete(Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 30)));
        assertTrue(r.aprovado());
        assertEquals(0, estoque.quantidades.get(1L));
    }

    @Test
    void ct09PedidoQueNaoEstaNovo() {
        PedidoService servico = servico();
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 1));
        servico.submete(pedido);
        assertThrows(IllegalStateException.class, () -> servico.submete(pedido));
    }

    @Test
    void ct10DonoConsultaStatus() {
        PedidoService servico = servico();
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 1));
        servico.submete(pedido);
        Pedido consultado = servico.recuperaPedidoDoCliente(pedido.getId(), Fixtures.cliente());
        assertEquals(Pedido.Status.APROVADO, consultado.getStatus());
        assertEquals(pedido.getId(), consultado.getId());
    }

    @Test
    void ct11OutroClienteNaoEnxergaPedido() {
        PedidoService servico = servico();
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaMargherita(), 1));
        servico.submete(pedido);
        assertThrows(PedidoNaoEncontradoException.class,
            () -> servico.recuperaPedidoDoCliente(pedido.getId(), Fixtures.outroCliente()));
    }

    @Test
    void ct12PedidoInexistente() {
        assertThrows(PedidoNaoEncontradoException.class,
            () -> servico().recuperaPedidoDoCliente(999, Fixtures.cliente()));
    }

    private Pedido pedidoAprovado(PedidoService servico) {
        Pedido pedido = Fixtures.pedido(new ItemPedido(Fixtures.pizzaCalabresa(), 2));
        servico.submete(pedido);
        return pedido;
    }

    @Test
    void ct13CancelaPedidoAprovado() {
        PedidoService servico = servico();
        Pedido pedido = pedidoAprovado(servico);
        assertEquals(28, estoque.quantidades.get(1L));
        servico.cancela(pedido.getId(), Fixtures.cliente());
        assertEquals(null, pedidos.recuperaPorId(pedido.getId()));
        assertEquals(30, estoque.quantidades.get(1L));
        assertEquals(30, estoque.quantidades.get(5L));
    }

    @Test
    void ct14PedidoPagoNaoPodeSerCancelado() {
        PedidoService servico = servico();
        Pedido pedido = pedidoAprovado(servico);
        pedido.setStatus(Pedido.Status.PAGO);
        assertThrows(PedidoNaoCancelavelException.class,
            () -> servico.cancela(pedido.getId(), Fixtures.cliente()));
        assertEquals(pedido, pedidos.recuperaPorId(pedido.getId()));
        assertEquals(28, estoque.quantidades.get(1L));
    }

    @Test
    void ct15PedidoEmPreparacaoNaoPodeSerCancelado() {
        PedidoService servico = servico();
        Pedido pedido = pedidoAprovado(servico);
        pedido.setStatus(Pedido.Status.PREPARACAO);
        assertThrows(PedidoNaoCancelavelException.class,
            () -> servico.cancela(pedido.getId(), Fixtures.cliente()));
    }

    @Test
    void ct16OutroClienteNaoCancela() {
        PedidoService servico = servico();
        Pedido pedido = pedidoAprovado(servico);
        assertThrows(PedidoNaoEncontradoException.class,
            () -> servico.cancela(pedido.getId(), Fixtures.outroCliente()));
        assertEquals(pedido, pedidos.recuperaPorId(pedido.getId()));
        assertEquals(28, estoque.quantidades.get(1L));
    }

    @Test
    void ct17CancelarDuasVezes() {
        PedidoService servico = servico();
        Pedido pedido = pedidoAprovado(servico);
        servico.cancela(pedido.getId(), Fixtures.cliente());
        assertThrows(PedidoNaoEncontradoException.class,
            () -> servico.cancela(pedido.getId(), Fixtures.cliente()));
        assertEquals(30, estoque.quantidades.get(1L));
    }
}
