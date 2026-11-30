package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.EstoqueService;

@Component
public class ReporEstoqueUC {
    private final EstoqueService estoque;
    public ReporEstoqueUC(EstoqueService estoque) { this.estoque = estoque; }

    @Transactional
    public void run(long ingredienteId, int quantidade) {
        estoque.repoe(ingredienteId, quantidade);
    }
}
