package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ClienteDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ItemPedidoDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ItemPedidoId;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.PedidoDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.MudancaStatusDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.MudancaStatus;

@Repository
@Transactional(readOnly = true)
public class PedidoRepositoryJpa implements PedidoRepository {
    private final EntityManager em;
    private final ProdutosRepository produtos;

    public PedidoRepositoryJpa(EntityManager em, ProdutosRepository produtos) {
        this.em = em;
        this.produtos = produtos;
    }

    @Override @Transactional public long salva(Pedido pedido) {
        PedidoDb db = new PedidoDb();
        db.cliente = em.getReference(ClienteDb.class, pedido.getCliente().getCpf());
        db.status = pedido.getStatus().name();
        db.dataHoraCriacao = pedido.getDataHoraCriacao();
        db.dataHoraPagamento = pedido.getDataHoraPagamento();
        db.enderecoEntrega = pedido.getEnderecoEntrega();
        db.valor = pedido.getValor();
        db.desconto = pedido.getDesconto();
        db.impostos = pedido.getImpostos();
        db.valorCobrado = pedido.getValorCobrado();
        em.persist(db);
        registra(db, Pedido.Status.NOVO, pedido.getDataHoraCriacao());
        registra(db, pedido.getStatus(), LocalDateTime.now());
        // IDENTITY fornece o id ao persistir, antes de criar as linhas dos itens.
        for (ItemPedido item : pedido.getItens()) {
            ItemPedidoDb linha = new ItemPedidoDb();
            linha.id = new ItemPedidoId(db.id, item.getItem().getId());
            linha.quantidade = item.getQuantidade();
            em.persist(linha);
        }
        return db.id;
    }

    @Override public Pedido recuperaPorId(long id) {
        PedidoDb db = em.find(PedidoDb.class, id);
        if (db == null) return null;
        List<ItemPedido> itens = em.createQuery(
            "SELECT i FROM ItemPedidoDb i WHERE i.id.pedidoId = :id ORDER BY i.id.produtoId", ItemPedidoDb.class)
            .setParameter("id", id).getResultList().stream()
            .map(i -> new ItemPedido(produtos.recuperaProdutoPorid(i.id.produtoId), i.quantidade))
            .toList();
        Pedido pedido = new Pedido(db.id, JpaConversor.cliente(db.cliente), itens,
            db.enderecoEntrega, db.dataHoraCriacao, db.dataHoraPagamento,
            Pedido.Status.valueOf(db.status), db.valor, db.desconto, db.impostos, db.valorCobrado);
        pedido.setDataHoraEntrega(db.dataHoraEntrega);
        return pedido;
    }

    @Override @Transactional public void atualizaStatus(Pedido pedido) {
        PedidoDb db = em.find(PedidoDb.class, pedido.getId());
        if (!db.status.equals(pedido.getStatus().name()))
            registra(db, pedido.getStatus(), pedido.getDataHoraEntrega() != null
                ? pedido.getDataHoraEntrega() : LocalDateTime.now());
        db.status = pedido.getStatus().name();
        db.dataHoraPagamento = pedido.getDataHoraPagamento();
        db.dataHoraEntrega = pedido.getDataHoraEntrega();
    }

    @Override @Transactional public void atualizaPagamento(Pedido pedido) {
        PedidoDb db = em.find(PedidoDb.class, pedido.getId());
        if (!db.status.equals(pedido.getStatus().name()))
            registra(db, pedido.getStatus(), pedido.getDataHoraPagamento());
        db.status = pedido.getStatus().name();
        db.dataHoraPagamento = pedido.getDataHoraPagamento();
    }

    @Override public List<Pedido> entreguesDoCliente(String cpf, LocalDateTime inicio, LocalDateTime fim) {
        return em.createQuery("SELECT p.id FROM PedidoDb p WHERE p.cliente.cpf = :cpf " +
            "AND p.status = 'ENTREGUE' AND p.dataHoraEntrega BETWEEN :inicio AND :fim " +
            "ORDER BY p.dataHoraEntrega", Long.class)
            .setParameter("cpf", cpf).setParameter("inicio", inicio).setParameter("fim", fim)
            .getResultList().stream().map(this::recuperaPorId).toList();
    }

    @Override @Transactional public void remove(long id) {
        em.createQuery("DELETE FROM MudancaStatusDb h WHERE h.pedido.id = :id")
            .setParameter("id", id).executeUpdate();
        em.createQuery("DELETE FROM ItemPedidoDb i WHERE i.id.pedidoId = :id")
            .setParameter("id", id).executeUpdate();
        PedidoDb db = em.find(PedidoDb.class, id);
        if (db != null) em.remove(db);
    }

    @Override public List<MudancaStatus> historico(long idPedido) {
        return em.createQuery("SELECT h FROM MudancaStatusDb h WHERE h.pedido.id = :id ORDER BY h.id", MudancaStatusDb.class)
            .setParameter("id", idPedido).getResultList().stream()
            .map(h -> new MudancaStatus(Pedido.Status.valueOf(h.status), h.dataHora)).toList();
    }

    private void registra(PedidoDb pedido, Pedido.Status status, LocalDateTime dataHora) {
        MudancaStatusDb evento = new MudancaStatusDb();
        evento.pedido = pedido;
        evento.status = status.name();
        evento.dataHora = dataHora;
        em.persist(evento);
    }

    @Override public int quantidadePedidosDesde(String cpf, LocalDateTime inicio) {
        Long count = em.createQuery("SELECT COUNT(p) FROM PedidoDb p " +
            "WHERE p.cliente.cpf = :cpf AND p.dataHoraCriacao >= :inicio", Long.class)
            .setParameter("cpf", cpf).setParameter("inicio", inicio).getSingleResult();
        return Math.toIntExact(count);
    }
}
