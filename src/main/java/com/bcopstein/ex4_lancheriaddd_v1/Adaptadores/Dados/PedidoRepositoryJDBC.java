package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

@Component
public class PedidoRepositoryJDBC implements PedidoRepository {
    private JdbcTemplate jdbcTemplate;

    @Autowired
    public PedidoRepositoryJDBC(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public long salva(Pedido pedido) {
        String sql = "INSERT INTO pedidos (cliente_cpf, status, data_hora_criacao, data_hora_pagamento, " +
                     "endereco_entrega, valor, desconto, impostos, valor_cobrado) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, pedido.getCliente().getCpf());
            ps.setString(2, pedido.getStatus().name());
            ps.setTimestamp(3, Timestamp.valueOf(pedido.getDataHoraCriacao()));
            ps.setTimestamp(4, pedido.getDataHoraPagamento() == null ? null : Timestamp.valueOf(pedido.getDataHoraPagamento()));
            ps.setString(5, pedido.getEnderecoEntrega());
            ps.setDouble(6, pedido.getValor());
            ps.setDouble(7, pedido.getDesconto());
            ps.setDouble(8, pedido.getImpostos());
            ps.setDouble(9, pedido.getValorCobrado());
            return ps;
        }, keyHolder);
        long id = keyHolder.getKey().longValue();

        for (ItemPedido item : pedido.getItens()) {
            jdbcTemplate.update(
                "INSERT INTO itens_pedido (pedido_id, produto_id, quantidade) VALUES (?, ?, ?)",
                id, item.getItem().getId(), item.getQuantidade());
        }
        return id;
    }

    @Override
    public int quantidadePedidosDesde(String cpfCliente, LocalDateTime inicio) {
        Integer total = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM pedidos WHERE cliente_cpf = ? AND data_hora_criacao >= ?",
            Integer.class, cpfCliente, Timestamp.valueOf(inicio));
        return total == null ? 0 : total;
    }
}
