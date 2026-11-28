package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoProgressivoLei2;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoUnicoLei1;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.RegraImposto;

/*
 * Casos de teste do servico de impostos (valores em centavos)
 *
 * CT01 LEI-1-2026 (10%): 15000 -> 1500
 * CT02 LEI-1-2026 com arredondamento: 4555 -> 455.5 -> 456
 * CT03 LEI-2-2026 abaixo da faixa (10%): 8000 -> 800
 * CT04 LEI-2-2026 exatamente na faixa: 10000 -> 1000
 * CT05 LEI-2-2026 acima da faixa: 15000 -> 1000 + 5000 * 15% = 1750
 * CT06 Lei desconhecida na configuracao -> IllegalArgumentException ao criar o servico
 * CT07 Valor zero -> imposto zero nas duas leis
 */
class ImpostoServiceTest {

    private List<RegraImposto> regras = List.of(new ImpostoUnicoLei1(), new ImpostoProgressivoLei2());

    @Test
    void ct01ImpostoUnico() {
        ImpostoService servico = new ImpostoService(regras, "LEI-1-2026");
        assertEquals("LEI-1-2026", servico.leiCorrente());
        assertEquals(1500.0, servico.calculaImposto(15000), 0.0);
    }

    @Test
    void ct02ImpostoUnicoArredonda() {
        assertEquals(456.0, new ImpostoService(regras, "LEI-1-2026").calculaImposto(4555), 0.0);
    }

    @Test
    void ct03ProgressivoAbaixoDaFaixa() {
        assertEquals(800.0, new ImpostoService(regras, "LEI-2-2026").calculaImposto(8000), 0.0);
    }

    @Test
    void ct04ProgressivoNaFaixa() {
        assertEquals(1000.0, new ImpostoService(regras, "LEI-2-2026").calculaImposto(10000), 0.0);
    }

    @Test
    void ct05ProgressivoAcimaDaFaixa() {
        assertEquals(1750.0, new ImpostoService(regras, "LEI-2-2026").calculaImposto(15000), 0.0);
    }

    @Test
    void ct06LeiDesconhecida() {
        assertThrows(IllegalArgumentException.class, () -> new ImpostoService(regras, "LEI-999"));
    }

    @Test
    void ct07ValorZero() {
        assertEquals(0.0, new ImpostoService(regras, "LEI-1-2026").calculaImposto(0), 0.0);
        assertEquals(0.0, new ImpostoService(regras, "LEI-2-2026").calculaImposto(0), 0.0);
    }
}
