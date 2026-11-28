package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos;

import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

@Component
public class SemDesconto implements RegraDesconto {
    public static final String CODIGO = "SEM_DESCONTO";

    @Override
    public String codigo() {
        return CODIGO;
    }

    @Override
    public double calcula(Pedido pedido) {
        return 0;
    }
}
