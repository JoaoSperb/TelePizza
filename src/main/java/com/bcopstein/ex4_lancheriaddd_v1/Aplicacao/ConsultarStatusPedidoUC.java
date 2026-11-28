package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ClienteService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

@Component
public class ConsultarStatusPedidoUC {
    private ClienteService clienteService;
    private PedidoService pedidoService;

    @Autowired
    public ConsultarStatusPedidoUC(ClienteService clienteService, PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
    }

    public StatusPedidoResponse run(String emailCliente, long idPedido) {
        Cliente cliente = clienteService.recuperaPorEmail(emailCliente);
        Pedido pedido = pedidoService.recuperaPedidoDoCliente(idPedido, cliente);
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus());
    }
}
