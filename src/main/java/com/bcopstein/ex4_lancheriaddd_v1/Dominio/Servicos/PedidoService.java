package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

@Service
public class PedidoService {
    private EstoqueService estoqueService;
    private DescontoService descontoService;
    private ImpostoService impostoService;
    private PedidoRepository pedidoRepository;
    private ProdutosRepository produtosRepository;

    @Autowired
    public PedidoService(EstoqueService estoqueService,
            DescontoService descontoService,
            ImpostoService impostoService,
            PedidoRepository pedidoRepository,
            ProdutosRepository produtosRepository) {
        this.estoqueService = estoqueService;
        this.descontoService = descontoService;
        this.impostoService = impostoService;
        this.pedidoRepository = pedidoRepository;
        this.produtosRepository = produtosRepository;
    }

    // UC6: verifica o estoque e, se possivel, calcula o custo, da baixa no estoque
    // e salva o pedido
    public ResultadoSubmissao submete(Pedido pedido) {
        if (pedido.getStatus() != Pedido.Status.NOVO)
            throw new IllegalStateException("Somente pedidos NOVO podem ser submetidos");

        List<Produto> indisponiveis = itensIndisponiveis(pedido.getItens());
        if (!indisponiveis.isEmpty()) {
            indisponiveis.forEach(produto -> produtosRepository.marcaIndisponivel(produto.getId()));
            return new ResultadoSubmissao(pedido, false, indisponiveis);
        }

        int valorItens = pedido.calculaValorItens();
        double desconto = descontoService.calculaDesconto(pedido);
        double impostos = impostoService.calculaImposto(valorItens);
        pedido.aprova(valorItens, desconto, impostos);

        estoqueService.baixa(pedido.getItens());
        pedido.setId(pedidoRepository.salva(pedido));
        return new ResultadoSubmissao(pedido, true, List.of());
    }

    // UC7: um cliente so enxerga os proprios pedidos; pedido de outro cliente conta
    // como inexistente
    public Pedido recuperaPedidoDoCliente(long idPedido, Cliente cliente) {
        Pedido pedido = pedidoRepository.recuperaPorId(idPedido);
        if (pedido == null || !pedido.pertenceA(cliente))
            throw new PedidoNaoEncontradoException(idPedido);
        return pedido;
    }

    // UC8: cancela um pedido aprovado e nao pago do proprio cliente, devolvendo o
    // estoque
    public void cancela(long idPedido, Cliente cliente) {
        Pedido pedido = recuperaPedidoDoCliente(idPedido, cliente);
        if (!pedido.podeSerCancelado())
            throw new PedidoNaoCancelavelException(idPedido, pedido.getStatus());
        estoqueService.devolve(pedido.getItens());
        pedidoRepository.remove(idPedido);
    }

    // UC10: pedidos entregues do cliente entre duas datas (inclusive)
    public List<Pedido> entreguesDoCliente(Cliente cliente, LocalDateTime inicio, LocalDateTime fim) {
        return pedidoRepository.entreguesDoCliente(cliente.getCpf(), inicio, fim);
    }

    // Ja marcados como indisponiveis + os que o estoque nao consegue atender agora
    // (sem repeticao)
    private List<Produto> itensIndisponiveis(List<ItemPedido> itens) {
        Map<Long, Produto> resultado = new LinkedHashMap<>();
        for (ItemPedido item : itens) {
            if (!produtosRepository.estaDisponivel(item.getItem().getId()))
                resultado.put(item.getItem().getId(), item.getItem());
        }
        for (Produto produto : estoqueService.itensNaoAtendidos(itens)) {
            resultado.put(produto.getId(), produto);
        }
        return List.copyOf(resultado.values());
    }
}
