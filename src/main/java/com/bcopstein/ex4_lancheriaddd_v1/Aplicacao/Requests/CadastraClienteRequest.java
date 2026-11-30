package com.bcopstein.ex4_lancheriaddd_v1.Aplicacao.Requests;


public record CadastraClienteRequest(String email, String senha, String nome, String cpf, String celular, String endereco) {
}