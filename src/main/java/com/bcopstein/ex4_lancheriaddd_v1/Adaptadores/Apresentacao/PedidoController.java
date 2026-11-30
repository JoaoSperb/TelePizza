package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import java.security.Principal;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.PedidoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao.Presenters.StatusPedidoPresenter;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.CancelarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ConsultarStatusPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.SubmeterPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests.SubmeterPedidoRequest;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.StatusPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Responses.SubmeterPedidoResponse;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoNaoCancelavelException;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.PedidoNaoEncontradoException;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.PagarPedidoUC;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ListarPedidosEntreguesUC;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private SubmeterPedidoUC submeterPedidoUC;
    private ConsultarStatusPedidoUC consultarStatusPedidoUC;
    private CancelarPedidoUC cancelarPedidoUC;
    private PagarPedidoUC pagarPedidoUC;
    
    private ListarPedidosEntreguesUC listarPedidosEntreguesUC;

    public PedidoController(SubmeterPedidoUC submeterPedidoUC,
            ConsultarStatusPedidoUC consultarStatusPedidoUC,
            CancelarPedidoUC cancelarPedidoUC,
            PagarPedidoUC pagarPedidoUC,
            ListarPedidosEntreguesUC listarPedidosEntreguesUC) {
        this.submeterPedidoUC = submeterPedidoUC;
        this.consultarStatusPedidoUC = consultarStatusPedidoUC;
        this.cancelarPedidoUC = cancelarPedidoUC;
        this.pagarPedidoUC = pagarPedidoUC;
        this.listarPedidosEntreguesUC = listarPedidosEntreguesUC;
    }

    // UC6: o cliente vem do usuario autenticado, nao do corpo da requisicao
    @PostMapping
    @CrossOrigin("*")
    public ResponseEntity<?> submeterPedido(Principal usuario, @RequestBody SubmeterPedidoRequest request) {
        try {
            SubmeterPedidoResponse response = submeterPedidoUC.run(usuario.getName(), request);
            return ResponseEntity.ok(montaPresenter(response));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // UC7: pedido inexistente ou de outro cliente responde 404
    @GetMapping("/{id}/status")
    @CrossOrigin("*")
    public ResponseEntity<?> consultarStatus(Principal usuario, @PathVariable("id") long id) {
        try {
            StatusPedidoResponse response = consultarStatusPedidoUC.run(usuario.getName(), id);
            return ResponseEntity.ok(new StatusPedidoPresenter(response.id(), response.status().name()));
        } catch (PedidoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/{id}/historico")
    public ResponseEntity<?> consultarHistorico(Principal usuario, @PathVariable("id") long id) {
        try {
            return ResponseEntity.ok(consultarStatusPedidoUC.historico(usuario.getName(), id));
        } catch (PedidoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // UC8: 404 se o pedido nao existe ou e de outro cliente; 409 se ja foi pago
    @DeleteMapping("/{id}")
    @CrossOrigin("*")
    public ResponseEntity<String> cancelarPedido(Principal usuario, @PathVariable("id") long id) {
        try {
            cancelarPedidoUC.run(usuario.getName(), id);
            return ResponseEntity.ok("Pedido cancelado: " + id);
        } catch (PedidoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (PedidoNaoCancelavelException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    // UC9: pagamento simulado; o pedido precisa estar APROVADO
    @PostMapping("/{id}/pagamento")
    @CrossOrigin("*")
    public ResponseEntity<String> pagarPedido(Principal usuario, @PathVariable("id") long id) {
        try {
            pagarPedidoUC.run(usuario.getName(), id);
            return ResponseEntity.ok("Pedido pago: " + id);
        } catch (PedidoNaoEncontradoException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    public record PedidoEntregue(long id, String endereco, double valorCobrado, LocalDateTime dataHoraEntrega) {
    }

    // UC10: pedidos entregues entre duas datas (formato AAAA-MM-DD), do usuario
    // logado
    @GetMapping("/entregues")
    @CrossOrigin("*")
    public ResponseEntity<?> entregues(Principal usuario,
            @RequestParam("inicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam("fim") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        try {
            List<PedidoEntregue> lista = listarPedidosEntreguesUC.run(usuario.getName(), inicio, fim).stream()
                    .map(p -> new PedidoEntregue(p.getId(), p.getEnderecoEntrega(), p.getValorCobrado(),
                            p.getDataHoraEntrega()))
                    .toList();
            return ResponseEntity.ok(lista);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private PedidoPresenter montaPresenter(SubmeterPedidoResponse response) {
        Pedido pedido = response.pedido();
        List<PedidoPresenter.ItemPresenter> itens = pedido.getItens().stream()
                .map(item -> new PedidoPresenter.ItemPresenter(
                        item.getItem().getId(),
                        item.getItem().getDescricao(),
                        item.getItem().getPreco(),
                        item.getQuantidade()))
                .toList();
        List<PedidoPresenter.ItemIndisponivelPresenter> indisponiveis = response.itensIndisponiveis().stream()
                .map(produto -> new PedidoPresenter.ItemIndisponivelPresenter(produto.getId(), produto.getDescricao()))
                .toList();

        if (!response.aprovado()) {
            return new PedidoPresenter(null, "NEGADO", pedido.getEnderecoEntrega(), itens,
                    0, 0, 0, 0, indisponiveis);
        }
        return new PedidoPresenter(pedido.getId(), pedido.getStatus().name(), pedido.getEnderecoEntrega(), itens,
                pedido.getValor(), pedido.getDesconto(), pedido.getImpostos(), pedido.getValorCobrado(), indisponiveis);
    }
}
