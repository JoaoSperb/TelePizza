package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.CardapioResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.CardapioService;

@Component
public class RecuperarCardapioUC {
    private CardapioService cardapioService;
    private final ProdutosRepository produtosRepository;

    @Autowired
    public RecuperarCardapioUC(CardapioService cardapioService, ProdutosRepository produtosRepository) {
        this.cardapioService = cardapioService;
        this.produtosRepository = produtosRepository;
    }

    public CardapioResponse run(long idCardapio) {
        Cardapio cardapio = cardapioService.recuperaCardapio(idCardapio);
        return montarResponse(cardapio);
    }

     // UC5: recupera o cardapio que foi definido como corrente pelo administrador.
    public CardapioResponse runCorrente() {
        Cardapio cardapio = cardapioService.recuperaCardapioCorrente();
        return montarResponse(cardapio);
    }

    private CardapioResponse montarResponse(Cardapio cardapio) {
        List<Produto> sugestoes = cardapioService.recuperaSugestoesDoChef();
        Map<Long, Boolean> disponibilidade = cardapio.getProdutos().stream()
            .collect(Collectors.toMap(Produto::getId, p -> produtosRepository.estaDisponivel(p.getId())));
        return new CardapioResponse(cardapio, sugestoes, disponibilidade);
    }
}
