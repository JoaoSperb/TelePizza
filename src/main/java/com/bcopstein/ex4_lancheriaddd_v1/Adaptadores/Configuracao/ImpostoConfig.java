package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Configuracao;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.ImpostoService;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.ImpostoUnicoLei1;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos.Impostos.RegraImposto;

// Le a variavel de ambiente IMPOSTO_LEI (padrao: LEI-1-2026) e monta o ImpostoService do dominio
@Configuration
public class ImpostoConfig {

    @Bean
    public ImpostoService impostoService(List<RegraImposto> regras,
                                         @Value("${IMPOSTO_LEI:" + ImpostoUnicoLei1.LEI + "}") String lei) {
        return new ImpostoService(regras, lei);
    }
}
