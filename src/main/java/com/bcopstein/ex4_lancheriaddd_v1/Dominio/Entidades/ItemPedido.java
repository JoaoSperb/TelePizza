package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

public class ItemPedido {
    private Produto item;
    private int quantidade;

    public ItemPedido(Produto item, int quantidade) {
        if (item == null)
            throw new IllegalArgumentException("Produto invalido");
        if (quantidade <= 0)
            throw new IllegalArgumentException("Quantidade invalida: " + quantidade);
        this.item = item;
        this.quantidade = quantidade;
    }

    public Produto getItem() { return item; }
    public int getQuantidade() { return quantidade; }
}
