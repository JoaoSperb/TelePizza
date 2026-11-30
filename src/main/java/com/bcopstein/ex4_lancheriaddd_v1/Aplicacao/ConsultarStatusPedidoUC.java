package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.MudancaStatus;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ClienteService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

@Component
public class ConsultarStatusPedidoUC {
    private ClienteService clienteService;
    private PedidoService pedidoService;
    private final PedidoRepository pedidoRepository;

    @Autowired
    public ConsultarStatusPedidoUC(ClienteService clienteService, PedidoService pedidoService,
                                  PedidoRepository pedidoRepository) {
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
        this.pedidoRepository = pedidoRepository;
    }

    public StatusPedidoResponse run(String emailCliente, long idPedido) {
        Cliente cliente = clienteService.recuperaPorEmail(emailCliente);
        Pedido pedido = pedidoService.recuperaPedidoDoCliente(idPedido, cliente);
        return new StatusPedidoResponse(pedido.getId(), pedido.getStatus());
    }

    public List<MudancaStatus> historico(String emailCliente, long idPedido) {
        Cliente cliente = clienteService.recuperaPorEmail(emailCliente);
        pedidoService.recuperaPedidoDoCliente(idPedido, cliente);
        return pedidoRepository.historico(idPedido);
    }
}
