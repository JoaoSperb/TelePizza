package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PoliticaDescontoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Descontos.RegraDesconto;

@Service
public class DescontoService {

    private PoliticaDescontoRepository politicaDescontoRepository;
    private Map<String, RegraDesconto> regrasPorCodigo;

    @Autowired
    public DescontoService(PoliticaDescontoRepository politicaDescontoRepository,
                           List<RegraDesconto> regras) {
        this.politicaDescontoRepository = politicaDescontoRepository;
        this.regrasPorCodigo = regras.stream()
            .collect(Collectors.toMap(RegraDesconto::codigo, Function.identity()));
    }

    public List<PoliticaDesconto> listaPoliticas() {
        return politicaDescontoRepository.todas();
    }

    public void definirPoliticaCorrente(String codigo) {
        if (!politicaDescontoRepository.existe(codigo))
            throw new IllegalArgumentException(
                "Politica de desconto inexistente: " + codigo
            );

        politicaDescontoRepository.definirCorrente(codigo);
    }

    // UC6: aplica a politica corrente. Sem politica corrente, nao ha desconto.
    public double calculaDesconto(Pedido pedido) {
        String codigo = politicaDescontoRepository.recuperaCodigoCorrente();
        if (codigo == null)
            return 0;
        RegraDesconto regra = regrasPorCodigo.get(codigo);
        if (regra == null)
            throw new IllegalStateException("Politica de desconto sem implementacao: " + codigo);
        return Math.round(regra.calcula(pedido));
    }
}
