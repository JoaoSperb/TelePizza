package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

// 5% sobre os itens quando o pedido tem 5 ou mais unidades no total
@Component
public class DescontoPorVolume implements RegraDesconto {
    public static final String CODIGO = "POR_VOLUME";
    public static final int MINIMO_UNIDADES = 5;
    public static final double PERCENTUAL = 0.05;

    @Override
    public String codigo() {
        return CODIGO;
    }

    @Override
    public double calcula(Pedido pedido) {
        int unidades = pedido.getItens().stream().mapToInt(ItemPedido::getQuantidade).sum();
        if (unidades >= MINIMO_UNIDADES)
            return pedido.calculaValorItens() * PERCENTUAL;
        return 0;
    }
}
