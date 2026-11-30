package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses;

import java.util.Map;
import java.util.List;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cardapio;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;

public class CardapioResponse {
    private Cardapio cardapio;
    private List<Produto> sugestoesDoChef;
    private Map<Long, Boolean> disponibilidade;
    
    public CardapioResponse(Cardapio cardapio, List<Produto> sugestoesDoChef, Map<Long, Boolean> disponibilidade) {
        this.cardapio = cardapio;
        this.sugestoesDoChef = sugestoesDoChef;
        this.disponibilidade = disponibilidade;
    }

    public Cardapio getCardapio() {
        return cardapio;
    }

    public List<Produto> getSugestoesDoChef() {
        return sugestoesDoChef;
    }
    public Map<Long, Boolean> disponibilidade() { return disponibilidade; }
}
