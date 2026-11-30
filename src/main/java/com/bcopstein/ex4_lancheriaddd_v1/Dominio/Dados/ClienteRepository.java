package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;

public interface ClienteRepository {
    // Retorna null se nao existir cliente associado ao email
    Cliente recuperaPorEmail(String email);

    // Retorna null se nao existir cliente com o cpf
    Cliente recuperaPorCpf(String cpf);

    void cadastra(Cliente cliente);
}
