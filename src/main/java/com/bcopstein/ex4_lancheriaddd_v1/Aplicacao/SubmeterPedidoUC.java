package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.CardapioService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ClienteService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ResultadoSubmissao;

@Component
public class SubmeterPedidoUC {
    private ClienteService clienteService;
    private CardapioService cardapioService;
    private PedidoService pedidoService;

    @Autowired
    public SubmeterPedidoUC(ClienteService clienteService,
                            CardapioService cardapioService,
                            PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.cardapioService = cardapioService;
        this.pedidoService = pedidoService;
    }

    // Transacao unica: verificacao do estoque, baixa e gravacao do pedido acontecem juntas
    @Transactional
    public SubmeterPedidoResponse run(String emailCliente, SubmeterPedidoRequest request) {
        if (request == null || request.itens() == null || request.itens().isEmpty())
            throw new IllegalArgumentException("Pedido sem itens");

        Cliente cliente = clienteService.recuperaPorEmail(emailCliente);
        List<ItemPedido> itens = montaItens(request.itens());
        String endereco = (request.enderecoEntrega() == null || request.enderecoEntrega().isBlank())
            ? cliente.getEndereco()
            : request.enderecoEntrega();

        Pedido pedido = new Pedido(cliente, itens, endereco, LocalDateTime.now());
        ResultadoSubmissao resultado = pedidoService.submete(pedido);
        return new SubmeterPedidoResponse(resultado.pedido(), resultado.aprovado(), resultado.itensIndisponiveis());
    }

    // So aceita produtos do cardapio corrente; o mesmo produto repetido tem as quantidades somadas
    private List<ItemPedido> montaItens(List<SubmeterPedidoRequest.ItemRequest> itensRequest) {
        Map<Long, Produto> produtosCardapio = cardapioService.recuperaCardapioCorrente().getProdutos().stream()
            .collect(Collectors.toMap(Produto::getId, Function.identity()));

        Map<Long, Integer> quantidades = new LinkedHashMap<>();
        for (SubmeterPedidoRequest.ItemRequest item : itensRequest) {
            if (!produtosCardapio.containsKey(item.produtoId()))
                throw new IllegalArgumentException("Produto fora do cardapio corrente: " + item.produtoId());
            if (item.quantidade() <= 0)
                throw new IllegalArgumentException("Quantidade invalida para o produto " + item.produtoId());
            quantidades.merge(item.produtoId(), item.quantidade(), Integer::sum);
        }

        return quantidades.entrySet().stream()
            .map(e -> new ItemPedido(produtosCardapio.get(e.getKey()), e.getValue()))
            .toList();
    }
}
