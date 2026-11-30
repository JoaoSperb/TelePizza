package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados;

import org.hibernate.Hibernate;

import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ClienteDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.IngredienteDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ProdutoDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.ReceitaDb;
import com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Dados.JpaModel.UsuarioDb;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PerfilUsuario;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

final class JpaConversor {
    private JpaConversor() {}

    static Usuario usuario(UsuarioDb db) {
        db = Hibernate.unproxy(db, UsuarioDb.class);
        return new Usuario(db.email, db.senha, PerfilUsuario.valueOf(db.perfil));
    }

    static Cliente cliente(ClienteDb db) {
        db = Hibernate.unproxy(db, ClienteDb.class);
        Usuario usuario = usuario(db.usuario);
        return new Cliente(db.cpf, db.nome, db.celular, db.endereco, usuario.getEmail(), usuario);
    }

    static Ingrediente ingrediente(IngredienteDb db) {
        db = Hibernate.unproxy(db, IngredienteDb.class);
        return new Ingrediente(db.id, db.descricao);
    }

    static Receita receita(ReceitaDb db) {
        db = Hibernate.unproxy(db, ReceitaDb.class);
        return new Receita(db.id, db.titulo, db.ingredientes.stream().map(JpaConversor::ingrediente).toList());
    }

    static Produto produto(ProdutoDb db) {
        db = Hibernate.unproxy(db, ProdutoDb.class);
        return new Produto(db.id, db.descricao, receita(db.receita), db.preco);
    }
}
