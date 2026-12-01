package br.inatel.c07;

import java.time.LocalDate;

// Classe modelo: cada objeto Projeto representa uma linha da tabela Projeto.
public class Projeto {

    private int codigo;
    private String nome;
    private String descricao;     // opcional (pode ser null)
    private LocalDate dataInicio;
    private LocalDate dataTermino;
    private double orcamento;
    private int codigoEmpresa;    // FK para Empresa (1:N)
    private int codigoProduto;    // FK para Produto com UNIQUE (1:1)

    public Projeto(int codigo, String nome, String descricao, LocalDate dataInicio, LocalDate dataTermino,
                   double orcamento, int codigoEmpresa, int codigoProduto) {
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.dataInicio = dataInicio;
        this.dataTermino = dataTermino;
        this.orcamento = orcamento;
        this.codigoEmpresa = codigoEmpresa;
        this.codigoProduto = codigoProduto;
    }

    public Projeto(String nome, String descricao, LocalDate dataInicio, LocalDate dataTermino,
                   double orcamento, int codigoEmpresa, int codigoProduto) {
        this(0, nome, descricao, dataInicio, dataTermino, orcamento, codigoEmpresa, codigoProduto);
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public LocalDate getDataInicio() { return dataInicio; }
    public LocalDate getDataTermino() { return dataTermino; }
    public double getOrcamento() { return orcamento; }
    public int getCodigoEmpresa() { return codigoEmpresa; }
    public int getCodigoProduto() { return codigoProduto; }

    @Override
    public String toString() {
        return "[" + codigo + "] " + nome + " | " + dataInicio + " a " + dataTermino
                + " | " + String.format("R$ %,.2f", orcamento)
                + " | empresa " + codigoEmpresa + " | produto " + codigoProduto;
    }
}
