package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ClienteService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

@Component
public class CancelarPedidoUC {
    private ClienteService clienteService;
    private PedidoService pedidoService;

    @Autowired
    public CancelarPedidoUC(ClienteService clienteService, PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
    }

    // Transacao unica: devolucao do estoque e remocao do pedido acontecem juntas
    @Transactional
    public void run(String emailCliente, long idPedido) {
        Cliente cliente = clienteService.recuperaPorEmail(emailCliente);
        pedidoService.cancela(idPedido, cliente);
    }
}
