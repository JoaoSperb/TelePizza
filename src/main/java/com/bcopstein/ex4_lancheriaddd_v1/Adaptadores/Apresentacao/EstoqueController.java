package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Apresentacao;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.ReporEstoqueUC;

@RestController
@RequestMapping("/estoque")
public class EstoqueController {
    private final ReporEstoqueUC repor;
    public EstoqueController(ReporEstoqueUC repor) { this.repor = repor; }
    public record ReposicaoRequest(int quantidade) {}

    @PostMapping("/ingredientes/{id}/reposicao")
    public ResponseEntity<String> repor(@PathVariable long id, @RequestBody ReposicaoRequest request) {
        try {
            repor.run(id, request.quantidade());
            return ResponseEntity.ok("Estoque reposto para ingrediente " + id);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
