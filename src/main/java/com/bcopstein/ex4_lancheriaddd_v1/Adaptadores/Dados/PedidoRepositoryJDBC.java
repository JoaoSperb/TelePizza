package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClienteRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

@Component
public class PedidoRepositoryJDBC implements PedidoRepository {
    private JdbcTemplate jdbcTemplate;
    private ClienteRepository clienteRepository;
    private ProdutosRepository produtosRepository;

    @Autowired
    public PedidoRepositoryJDBC(JdbcTemplate jdbcTemplate,
            ClienteRepository clienteRepository,
            ProdutosRepository produtosRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.clienteRepository = clienteRepository;
        this.produtosRepository = produtosRepository;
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
            ps.setTimestamp(4,
                    pedido.getDataHoraPagamento() == null ? null : Timestamp.valueOf(pedido.getDataHoraPagamento()));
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
    public Pedido recuperaPorId(long id) {
        List<ItemPedido> itens = jdbcTemplate.query(
                "SELECT produto_id, quantidade FROM itens_pedido WHERE pedido_id = ?",
                ps -> ps.setLong(1, id),
                (rs, rowNum) -> new ItemPedido(
                        produtosRepository.recuperaProdutoPorid(rs.getLong("produto_id")),
                        rs.getInt("quantidade")));

        List<Pedido> pedidos = jdbcTemplate.query(
                "SELECT id, cliente_cpf, status, data_hora_criacao, data_hora_pagamento, data_hora_entrega, " +
                        "endereco_entrega, valor, desconto, impostos, valor_cobrado FROM pedidos WHERE id = ?",
                ps -> ps.setLong(1, id),
                (rs, rowNum) -> {
                    Cliente cliente = clienteRepository.recuperaPorCpf(rs.getString("cliente_cpf"));
                    Timestamp pagamento = rs.getTimestamp("data_hora_pagamento");
                    Timestamp entrega = rs.getTimestamp("data_hora_entrega");
                    Pedido pedido = new Pedido(
                            rs.getLong("id"),
                            cliente,
                            itens,
                            rs.getString("endereco_entrega"),
                            rs.getTimestamp("data_hora_criacao").toLocalDateTime(),
                            pagamento == null ? null : pagamento.toLocalDateTime(),
                            Pedido.Status.valueOf(rs.getString("status")),
                            rs.getDouble("valor"),
                            rs.getDouble("desconto"),
                            rs.getDouble("impostos"),
                            rs.getDouble("valor_cobrado"));
                    pedido.setDataHoraEntrega(entrega == null ? null : entrega.toLocalDateTime());
                    return pedido;
                });
        return pedidos.isEmpty() ? null : pedidos.getFirst();
    }

    @Override
    public void atualizaStatus(Pedido pedido) {
        jdbcTemplate.update(
                "UPDATE pedidos SET status = ?, data_hora_pagamento = ?, data_hora_entrega = ? WHERE id = ?",
                pedido.getStatus().name(),
                pedido.getDataHoraPagamento() == null ? null : Timestamp.valueOf(pedido.getDataHoraPagamento()),
                pedido.getDataHoraEntrega() == null ? null : Timestamp.valueOf(pedido.getDataHoraEntrega()),
                pedido.getId());
    }

    @Override
    public void atualizaPagamento(Pedido pedido) {
        jdbcTemplate.update(
                "UPDATE pedidos SET status = ?, data_hora_pagamento = ? WHERE id = ?",
                pedido.getStatus().name(),
                pedido.getDataHoraPagamento() == null ? null : Timestamp.valueOf(pedido.getDataHoraPagamento()),
                pedido.getId());
    }

    @Override
    public List<Pedido> entreguesDoCliente(String cpfCliente, LocalDateTime inicio, LocalDateTime fim) {
        List<Long> ids = jdbcTemplate.query(
                "SELECT id FROM pedidos WHERE cliente_cpf = ? AND status = 'ENTREGUE' " +
                        "AND data_hora_entrega BETWEEN ? AND ? ORDER BY data_hora_entrega",
                (rs, rowNum) -> rs.getLong("id"),
                cpfCliente, Timestamp.valueOf(inicio), Timestamp.valueOf(fim));
        return ids.stream().map(this::recuperaPorId).toList();
    }

    @Override
    public void remove(long id) {
        jdbcTemplate.update("DELETE FROM itens_pedido WHERE pedido_id = ?", id);
        jdbcTemplate.update("DELETE FROM pedidos WHERE id = ?", id);
    }

    @Override
    public int quantidadePedidosDesde(String cpfCliente, LocalDateTime inicio) {
        Integer total = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM pedidos WHERE cliente_cpf = ? AND data_hora_criacao >= ?",
                Integer.class, cpfCliente, Timestamp.valueOf(inicio));
        return total == null ? 0 : total;
    }
}