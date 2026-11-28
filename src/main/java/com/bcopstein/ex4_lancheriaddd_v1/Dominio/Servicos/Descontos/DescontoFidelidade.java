package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

// 7% sobre os itens para clientes com mais de 3 pedidos nos ultimos 20 dias (regra do enunciado)
@Component
public class DescontoFidelidade implements RegraDesconto {
    public static final String CODIGO = "FIDELIDADE";
    public static final int DIAS = 20;
    public static final int MINIMO_PEDIDOS = 3;
    public static final double PERCENTUAL = 0.07;

    private final PedidoRepository pedidoRepository;

    @Autowired
    public DescontoFidelidade(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Override
    public String codigo() {
        return CODIGO;
    }

    @Override
    public double calcula(Pedido pedido) {
        LocalDateTime inicio = pedido.getDataHoraCriacao().minusDays(DIAS);
        int anteriores = pedidoRepository.quantidadePedidosDesde(pedido.getCliente().getCpf(), inicio);
        if (anteriores > MINIMO_PEDIDOS)
            return pedido.calculaValorItens() * PERCENTUAL;
        return 0;
    }
}
