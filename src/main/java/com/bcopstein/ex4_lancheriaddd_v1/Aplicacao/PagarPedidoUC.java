package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ClienteService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.EstoqueService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ICozinhaService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PagamentoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

// UC9: paga um pedido APROVADO. Se o pagamento for aprovado, o pedido segue para a cozinha.
// Se for recusado, o estoque e devolvido e o pedido e removido (mesmo criterio do cancelamento).
@Component
public class PagarPedidoUC {
    private ClienteService clienteService;
    private PedidoService pedidoService;
    private PedidoRepository pedidoRepository;
    private PagamentoService pagamentoService;
    private EstoqueService estoqueService;
    private ICozinhaService cozinhaService;

    @Autowired
    public PagarPedidoUC(ClienteService clienteService, PedidoService pedidoService,
                         PedidoRepository pedidoRepository, PagamentoService pagamentoService,
                         EstoqueService estoqueService, ICozinhaService cozinhaService) {
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
        this.pedidoRepository = pedidoRepository;
        this.pagamentoService = pagamentoService;
        this.estoqueService = estoqueService;
        this.cozinhaService = cozinhaService;
    }

    // Transacao unica: pagamento, gravacao e devolucao do estoque acontecem juntas
    @Transactional
    public void run(String emailCliente, long idPedido) {
        Cliente cliente = clienteService.recuperaPorEmail(emailCliente);
        Pedido pedido = pedidoService.recuperaPedidoDoCliente(idPedido, cliente);
        if (pedido.getStatus() != Pedido.Status.APROVADO)
            throw new IllegalStateException("Pedido " + idPedido + " nao esta aprovado para pagamento");

        if (pagamentoService.pagar(idPedido, pedido.getValorCobrado())) {
            pedido.marcaPago(LocalDateTime.now());
            pedidoRepository.atualizaPagamento(pedido);
            cozinhaService.chegadaDePedido(pedido);
        } else {
            estoqueService.devolve(pedido.getItens());
            pedidoRepository.remove(idPedido);
        }
    }
}