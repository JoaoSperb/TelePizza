package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.HashSenha;

@Component
public class BCryptSenhaHasher implements HashSenha {
    private final PasswordEncoder encoder;

    public BCryptSenhaHasher(PasswordEncoder encoder) {
        this.encoder = encoder;
    }

    @Override
    public String hash(String senha) {
        return encoder.encode(senha);
    }
}