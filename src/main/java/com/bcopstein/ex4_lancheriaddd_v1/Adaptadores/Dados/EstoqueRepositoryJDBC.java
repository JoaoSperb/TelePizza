package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;

@Component
public class EstoqueRepositoryJDBC implements EstoqueRepository {
    private JdbcTemplate jdbcTemplate;

    @Autowired
    public EstoqueRepositoryJDBC(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Map<Long, Integer> quantidadesPorIngrediente() {
        Map<Long, Integer> quantidades = new HashMap<>();
        jdbcTemplate.query(
            "SELECT ingrediente_id, quantidade FROM itensEstoque",
            rs -> {
                quantidades.merge(rs.getLong("ingrediente_id"), rs.getInt("quantidade"), Integer::sum);
            });
        return quantidades;
    }

    @Override
    public void repoe(Map<Long, Integer> porcoesPorIngrediente) {
        porcoesPorIngrediente.forEach((ingredienteId, porcoes) ->
            jdbcTemplate.update(
                "UPDATE itensEstoque SET quantidade = quantidade + ? WHERE ingrediente_id = ?",
                porcoes, ingredienteId));
    }

    @Override
    public void baixa(Map<Long, Integer> porcoesPorIngrediente) {
        porcoesPorIngrediente.forEach((ingredienteId, porcoes) ->
            jdbcTemplate.update(
                "UPDATE itensEstoque SET quantidade = quantidade - ? WHERE ingrediente_id = ?",
                porcoes, ingredienteId));
    }
}
