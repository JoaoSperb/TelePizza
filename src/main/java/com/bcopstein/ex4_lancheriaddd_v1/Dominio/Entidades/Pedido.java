package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades;

import java.time.LocalDateTime;
import java.util.List;

public class Pedido {
    public enum Status {
        NOVO,
        APROVADO,
        PAGO,
        AGUARDANDO,
        PREPARACAO,
        PRONTO,
        TRANSPORTE,
        ENTREGUE
    }

    private long id;
    private Cliente cliente;
    private LocalDateTime dataHoraPagamento;
    private LocalDateTime dataHoraEntrega;
    private List<ItemPedido> itens;
    private Status status;
    private double valor;
    private double impostos;
    private double desconto;
    private double valorCobrado;
    private String enderecoEntrega;
    private LocalDateTime dataHoraCriacao;

    // UC6: construtor usado ao submeter um pedido (status NOVO, valores ainda nao
    // calculados)
    public Pedido(Cliente cliente, List<ItemPedido> itens, String enderecoEntrega, LocalDateTime dataHoraCriacao) {
        if (cliente == null)
            throw new IllegalArgumentException("Cliente invalido");
        if (itens == null || itens.isEmpty())
            throw new IllegalArgumentException("Pedido sem itens");
        if (enderecoEntrega == null || enderecoEntrega.isBlank())
            throw new IllegalArgumentException("Endereco de entrega invalido");
        this.id = 0;
        this.cliente = cliente;
        this.itens = itens;
        this.enderecoEntrega = enderecoEntrega;
        this.dataHoraCriacao = dataHoraCriacao;
        this.dataHoraPagamento = null;
        this.status = Status.NOVO;
    }

    // UC7: reconstroi um pedido ja gravado (usado pelo repositorio)
    public Pedido(long id, Cliente cliente, List<ItemPedido> itens, String enderecoEntrega,
            LocalDateTime dataHoraCriacao, LocalDateTime dataHoraPagamento, Pedido.Status status,
            double valor, double desconto, double impostos, double valorCobrado) {
        this(id, cliente, dataHoraPagamento, itens, status, valor, impostos, desconto, valorCobrado);
        this.enderecoEntrega = enderecoEntrega;
        this.dataHoraCriacao = dataHoraCriacao;
    }

    public Pedido(long id, Cliente cliente, LocalDateTime dataHoraPagamento, List<ItemPedido> itens,
            Pedido.Status status, double valor, double impostos, double desconto, double valorCobrado) {
        this.id = id;
        this.cliente = cliente;
        this.dataHoraPagamento = dataHoraPagamento;
        this.itens = itens;
        this.status = status;
        this.valor = valor;
        this.impostos = impostos;
        this.desconto = desconto;
        this.valorCobrado = valorCobrado;
    }

    public long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDateTime getDataHoraPagamento() {
        return dataHoraPagamento;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public double getValor() {
        return valor;
    }

    public double getImpostos() {
        return impostos;
    }

    public double getDesconto() {
        return desconto;
    }

    public double getValorCobrado() {
        return valorCobrado;
    }

    public String getEnderecoEntrega() {
        return enderecoEntrega;
    }

    public LocalDateTime getDataHoraCriacao() {
        return dataHoraCriacao;
    }

    // UC8: so pode cancelar enquanto nao foi pago
    public boolean podeSerCancelado() {
        return status == Status.NOVO || status == Status.APROVADO;
    }

    public boolean pertenceA(Cliente outro) {
        return outro != null && cliente.getCpf().equals(outro.getCpf());
    }

    public void setId(long id) {
        this.id = id;
    }

    // Soma de preco * quantidade de todos os itens (em centavos)
    public int calculaValorItens() {
        return itens.stream()
                .mapToInt(item -> item.getItem().getPreco() * item.getQuantidade())
                .sum();
    }

    // Registra o resultado do calculo de custo e aprova o pedido
    public void aprova(double valor, double desconto, double impostos) {
        if (status != Status.NOVO)
            throw new IllegalStateException("Somente pedidos NOVO podem ser aprovados");
        this.valor = valor;
        this.desconto = desconto;
        this.impostos = impostos;
        this.valorCobrado = valor - desconto + impostos;
        this.status = Status.APROVADO;
    }

    // UC9: registra o pagamento aprovado e muda o status para PAGO
    public void marcaPago(LocalDateTime agora) {
        if (status != Status.APROVADO)
            throw new IllegalStateException("Somente pedidos APROVADO podem ser pagos");
        this.dataHoraPagamento = agora;
        this.status = Status.PAGO;
    }

    public LocalDateTime getDataHoraEntrega() {
        return dataHoraEntrega;
    }

    // Usado pelo repositorio ao reconstruir o pedido do banco
    public void setDataHoraEntrega(LocalDateTime dataHoraEntrega) {
        this.dataHoraEntrega = dataHoraEntrega;
    }

    // Entrega simulada: so pedidos em TRANSPORTE podem ser marcados como entregues
    public void marcaEntregue(LocalDateTime agora) {
        if (status != Status.TRANSPORTE)
            throw new IllegalStateException("Somente pedidos em TRANSPORTE podem ser entregues");
        this.status = Status.ENTREGUE;
        this.dataHoraEntrega = agora;
    }
}
