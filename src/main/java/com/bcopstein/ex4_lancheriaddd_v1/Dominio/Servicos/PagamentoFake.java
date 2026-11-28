package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import org.springframework.stereotype.Service;

// Pagamento simulado: sempre aprova (UC9)
@Service
public class PagamentoFake implements PagamentoService {
    @Override
    public boolean pagar(long idPedido, double valor) {
        return true;
    }
}