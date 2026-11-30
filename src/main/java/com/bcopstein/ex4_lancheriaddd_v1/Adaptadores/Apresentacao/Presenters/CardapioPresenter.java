package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters;

import java.util.LinkedList;
import java.util.List;

public class CardapioPresenter {
    public class ItemCardapioPresenter{
        private Long id;
        private String descricao;
        private int preco;
        private boolean indicacao;
        private boolean disponivel;
        
        public ItemCardapioPresenter(Long id, String descricao, int preco, boolean indicacao, boolean disponivel) {
            this.id = id;
            this.descricao = descricao;
            this.preco = preco;
            this.indicacao = indicacao;
            this.disponivel = disponivel;
        }

        public Long getId() {
            return id;
        }

        public String getDescricao() {
            return descricao;
        }

        public int getPreco() {
            return preco;
        }

        public boolean isIndicacao() {
            return indicacao;
        }
        public boolean isDisponivel() { return disponivel; }
    }

    private String titulo;
    private List<ItemCardapioPresenter> itens;

    public CardapioPresenter(String titulo){
        this.titulo = titulo;
        itens = new LinkedList<>();
    }

    public String getTitulo(){
        return titulo;
    }

    public void insereItem(long id,String titulo,int preco,boolean sugestao,boolean disponivel){
        itens.add(new ItemCardapioPresenter(id, titulo, preco, sugestao, disponivel));
    }
    
    public List<ItemCardapioPresenter> getItens() {
        return itens;
    }

    public void add(ItemCardapioPresenter item){
        itens.add(item);
    }
}
