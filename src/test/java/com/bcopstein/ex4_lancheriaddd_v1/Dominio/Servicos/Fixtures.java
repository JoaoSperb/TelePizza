package com.bcopstein.ex4_lancheriaddd_v1.Dominio.Servicos;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.EstoqueRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PedidoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.PoliticaDescontoRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ProdutosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Ingrediente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.ItemPedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Pedido;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.PoliticaDesconto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Produto;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Receita;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

// Objetos e repositorios em memoria usados pelos testes unitarios (sem banco e sem Spring)
public class Fixtures {
    public static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 27, 20, 0);

    public static final Ingrediente DISCO = new Ingrediente(1, "Disco de pizza");
    public static final Ingrediente MUSSARELA = new Ingrediente(3, "Porcao de mussarela");
    public static final Ingrediente CALABRESA = new Ingrediente(5, "Porcao de calabresa");
    public static final Ingrediente MOLHO = new Ingrediente(6, "Molho de tomate");

    // Pizza calabresa: R$ 55,00 / Pizza margherita: R$ 40,00
    public static Produto pizzaCalabresa() {
        return new Produto(1, "Pizza calabresa",
            new Receita(1, "Pizza calabresa", List.of(DISCO, MOLHO, MUSSARELA, CALABRESA)), 5500);
    }

    public static Produto pizzaMargherita() {
        return new Produto(3, "Pizza margherita",
            new Receita(3, "Pizza margherita", List.of(DISCO, MOLHO, MUSSARELA)), 4000);
    }

    public static Cliente cliente() {
        return new Cliente("9001", "Huguinho Pato", "51985744566", "Rua das Flores, 100",
            "huguinho.pato@email.com", new Usuario("huguinho.pato@email.com", "x"));
    }

    public static Cliente outroCliente() {
        return new Cliente("9002", "Luizinho Pato", "5199172079", "Av. Central, 200",
            "zezinho.pato@email.com", new Usuario("zezinho.pato@email.com", "x"));
    }

    public static Pedido pedido(ItemPedido... itens) {
        return new Pedido(cliente(), List.of(itens), "Rua das Flores, 100", AGORA);
    }

    public static class EstoqueEmMemoria implements EstoqueRepository {
        public final Map<Long, Integer> quantidades = new HashMap<>();

        public EstoqueEmMemoria comTodos(int quantidade) {
            for (long id = 1; id <= 9; id++)
                quantidades.put(id, quantidade);
            return this;
        }

        @Override
        public Map<Long, Integer> quantidadesPorIngrediente() {
            return new HashMap<>(quantidades);
        }

        @Override
        public void baixa(Map<Long, Integer> porcoes) {
            porcoes.forEach((id, qtd) -> quantidades.merge(id, -qtd, Integer::sum));
        }

        @Override
        public void repoe(Map<Long, Integer> porcoes) {
            porcoes.forEach((id, qtd) -> quantidades.merge(id, qtd, Integer::sum));
        }
    }

    public static class PedidosEmMemoria implements PedidoRepository {
        public int pedidosAnteriores = 0;
        public int salvos = 0;
        public final Map<Long, Pedido> porId = new HashMap<>();

        @Override
        public long salva(Pedido pedido) {
            salvos++;
            long id = 100 + salvos;
            porId.put(id, pedido);
            return id;
        }

        @Override
        public Pedido recuperaPorId(long id) {
            return porId.get(id);
        }

        @Override
        public void remove(long id) {
            porId.remove(id);
        }

        @Override
        public int quantidadePedidosDesde(String cpfCliente, LocalDateTime inicio) {
            return pedidosAnteriores;
        }
    }

    public static class PoliticasEmMemoria implements PoliticaDescontoRepository {
        public String corrente;

        public PoliticasEmMemoria(String corrente) {
            this.corrente = corrente;
        }

        @Override
        public List<PoliticaDesconto> todas() {
            return List.of();
        }

        @Override
        public boolean existe(String codigo) {
            return true;
        }

        @Override
        public void definirCorrente(String codigo) {
            corrente = codigo;
        }

        @Override
        public String recuperaCodigoCorrente() {
            return corrente;
        }
    }

    public static class ProdutosEmMemoria implements ProdutosRepository {
        public final java.util.Set<Long> indisponiveis = new java.util.HashSet<>();

        @Override
        public Produto recuperaProdutoPorid(long id) {
            return null;
        }

        @Override
        public List<Produto> recuperaProdutosCardapio(long id) {
            return List.of();
        }

        @Override
        public boolean estaDisponivel(long id) {
            return !indisponiveis.contains(id);
        }

        @Override
        public void marcaIndisponivel(long id) {
            indisponiveis.add(id);
        }

        @Override
        public void reativaProdutosComEstoque(Map<Long, Integer> quantidades) {
            indisponiveis.removeIf(id -> {
                Produto produto = switch (id.intValue()) {
                    case 1 -> pizzaCalabresa();
                    case 3 -> pizzaMargherita();
                    default -> null;
                };
                return produto != null && produto.getReceita().getIngredientes().stream()
                    .allMatch(i -> quantidades.getOrDefault(i.getId(), 0) > 0);
            });
        }
    }
}
