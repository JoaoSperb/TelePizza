package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/** Mapeamentos de banco isolados das entidades de negocio. */
public final class JpaModel {
    private JpaModel() {}

    @Entity(name = "UsuarioDb")
    @Table(name = "usuarios")
    public static class UsuarioDb {
        @Id public String email;
        public String senha;
        public String perfil;
        protected UsuarioDb() {}
    }

    @Entity(name = "ClienteDb")
    @Table(name = "clientes")
    public static class ClienteDb {
        @Id public String cpf;
        public String nome;
        public String celular;
        public String endereco;
        @OneToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "usuario_email", nullable = false, unique = true)
        public UsuarioDb usuario;
        protected ClienteDb() {}
    }

    @Entity(name = "IngredienteDb")
    @Table(name = "ingredientes")
    public static class IngredienteDb {
        @Id public Long id;
        public String descricao;
        protected IngredienteDb() {}
    }

    @Entity(name = "EstoqueDb")
    // O script cria itensEstoque sem aspas (ITENSESTOQUE no H2).
    // Sem camelCase, a estrategia de nomes do Hibernate nao insere sublinhado.
    @Table(name = "itensestoque")
    public static class EstoqueDb {
        @Id public Long id;
        public int quantidade;
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "ingrediente_id")
        public IngredienteDb ingrediente;
        protected EstoqueDb() {}
    }

    @Entity(name = "ReceitaDb")
    @Table(name = "receitas")
    public static class ReceitaDb {
        @Id public Long id;
        public String titulo;
        @ManyToMany(fetch = FetchType.LAZY)
        @JoinTable(name = "receita_ingrediente",
            joinColumns = @JoinColumn(name = "receita_id"),
            inverseJoinColumns = @JoinColumn(name = "ingrediente_id"))
        public List<IngredienteDb> ingredientes = new ArrayList<>();
        protected ReceitaDb() {}
    }

    @Entity(name = "ProdutoDb")
    @Table(name = "produtos")
    public static class ProdutoDb {
        @Id public Long id;
        public String descricao;
        public int preco;
        public boolean disponivel;
        @OneToOne(fetch = FetchType.LAZY)
        @JoinTable(name = "produto_receita",
            joinColumns = @JoinColumn(name = "produto_id"),
            inverseJoinColumns = @JoinColumn(name = "receita_id"))
        public ReceitaDb receita;
        protected ProdutoDb() {}
    }

    @Entity(name = "CardapioDb")
    @Table(name = "cardapios")
    public static class CardapioDb {
        @Id public Long id;
        public String titulo;
        public boolean corrente;
        @ManyToMany(fetch = FetchType.LAZY)
        @JoinTable(name = "cardapio_produto",
            joinColumns = @JoinColumn(name = "cardapio_id"),
            inverseJoinColumns = @JoinColumn(name = "produto_id"))
        public List<ProdutoDb> produtos = new ArrayList<>();
        protected CardapioDb() {}
    }

    @Entity(name = "PoliticaDb")
    @Table(name = "politicas_desconto")
    public static class PoliticaDb {
        @Id public String codigo;
        public String descricao;
        public boolean corrente;
        protected PoliticaDb() {}
    }

    @Entity(name = "PedidoDb")
    @Table(name = "pedidos")
    public static class PedidoDb {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "cliente_cpf", nullable = false)
        public ClienteDb cliente;
        public String status;
        @Column(name = "data_hora_criacao") public LocalDateTime dataHoraCriacao;
        @Column(name = "data_hora_pagamento") public LocalDateTime dataHoraPagamento;
        @Column(name = "data_hora_entrega") public LocalDateTime dataHoraEntrega;
        @Column(name = "endereco_entrega") public String enderecoEntrega;
        public double valor;
        public double desconto;
        public double impostos;
        @Column(name = "valor_cobrado") public double valorCobrado;
        protected PedidoDb() {}
    }

    @Entity(name = "MudancaStatusDb")
    @Table(name = "historico_status_pedido")
    public static class MudancaStatusDb {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "pedido_id", nullable = false)
        public PedidoDb pedido;
        public String status;
        @Column(name = "data_hora", nullable = false) public LocalDateTime dataHora;
        protected MudancaStatusDb() {}
    }

    @Embeddable
    public static class ItemPedidoId implements Serializable {
        @Column(name = "pedido_id") public Long pedidoId;
        @Column(name = "produto_id") public Long produtoId;
        protected ItemPedidoId() {}
        public ItemPedidoId(long pedidoId, long produtoId) {
            this.pedidoId = pedidoId;
            this.produtoId = produtoId;
        }
        @Override public boolean equals(Object obj) {
            return obj instanceof ItemPedidoId other && Objects.equals(pedidoId, other.pedidoId)
                && Objects.equals(produtoId, other.produtoId);
        }
        @Override public int hashCode() { return Objects.hash(pedidoId, produtoId); }
    }

    @Entity(name = "ItemPedidoDb")
    @Table(name = "itens_pedido")
    public static class ItemPedidoDb {
        @EmbeddedId public ItemPedidoId id;
        public int quantidade;
        protected ItemPedidoDb() {}
    }
}
