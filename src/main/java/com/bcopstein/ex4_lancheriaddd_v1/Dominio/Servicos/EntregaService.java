package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.time.LocalDateTime;
import java.util.Queue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;

// Entrega simulada: um entregador por vez. Grava TRANSPORTE e ENTREGUE no banco, com data e hora.
@Service
public class EntregaService implements IEntregaService {
    private Queue<Pedido> filaEntrega;
    private boolean entregadorOcupado;
    private ScheduledExecutorService scheduler;
    private PedidoRepository pedidoRepository;

    @Autowired
    public EntregaService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
        filaEntrega = new LinkedBlockingQueue<Pedido>();
        entregadorOcupado = false;
        scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    @Override public synchronized void chegadaDePedido(Pedido pedido) {
        filaEntrega.add(pedido);
        if (!entregadorOcupado) {
            atribuiEntregador();
        }
    }

    private synchronized void atribuiEntregador() {
        Pedido prox = filaEntrega.poll();
        if (prox == null) {
            entregadorOcupado = false;
            return;
        }
        entregadorOcupado = true;
        scheduler.schedule(() -> saiuParaEntrega(prox), 2, TimeUnit.SECONDS);
    }

    private synchronized void saiuParaEntrega(Pedido pedido) {
        pedido.setStatus(Pedido.Status.TRANSPORTE);
        pedidoRepository.atualizaStatus(pedido);
        scheduler.schedule(() -> entregue(pedido), 4, TimeUnit.SECONDS);
    }

    private synchronized void entregue(Pedido pedido) {
        pedido.marcaEntregue(LocalDateTime.now());
        pedidoRepository.atualizaStatus(pedido);
        atribuiEntregador();
    }
}
