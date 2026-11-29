package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ClienteService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoService;

// UC10: pedidos entregues do cliente logado entre duas datas (inclusive)
@Component
public class ListarPedidosEntreguesUC {
    private ClienteService clienteService;
    private PedidoService pedidoService;

    @Autowired
    public ListarPedidosEntreguesUC(ClienteService clienteService, PedidoService pedidoService) {
        this.clienteService = clienteService;
        this.pedidoService = pedidoService;
    }

    public List<Pedido> run(String emailCliente, LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null)
            throw new IllegalArgumentException("Informe a data inicial e a data final");
        if (fim.isBefore(inicio))
            throw new IllegalArgumentException("A data final deve ser igual ou posterior a inicial");
        Cliente cliente = clienteService.recuperaPorEmail(emailCliente);
        return pedidoService.entreguesDoCliente(cliente, inicio.atStartOfDay(), fim.atTime(LocalTime.MAX));
    }
}