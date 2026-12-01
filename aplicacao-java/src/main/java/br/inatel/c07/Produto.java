package br.inatel.c07;

// Classe modelo: cada objeto Produto representa uma linha da tabela Produto.
public class Produto {

    private int codigo;
    private String nome;
    private String descricao;     // opcional (pode ser null)
    private String categoria;
    private double valor;

    public Produto(int codigo, String nome, String descricao, String categoria, double valor) {
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.categoria = categoria;
        this.valor = valor;
    }

    public Produto(String nome, String descricao, String categoria, double valor) {
        this(0, nome, descricao, categoria, valor);
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getCategoria() { return categoria; }
    public double getValor() { return valor; }

    @Override
    public String toString() {
        return "[" + codigo + "] " + nome + " | " + categoria + " | " + String.format("R$ %,.2f", valor)
                + " | " + (descricao == null ? "-" : descricao);
    }
}
