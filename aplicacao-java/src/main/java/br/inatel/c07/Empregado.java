package br.inatel.c07;

import java.time.LocalDate;

// Classe modelo: cada objeto Empregado representa uma linha da tabela Empregado.
public class Empregado {

    private int codigo;
    private String nome;
    private String cpf;
    private LocalDate dataNascimento;
    private String cargo;
    private double salario;
    private int codigoSetor;              // FK para Setor (1:N)
    private Integer codigoResponsavel;    // FK para o próprio Empregado; null = sem responsável

    public Empregado(int codigo, String nome, String cpf, LocalDate dataNascimento, String cargo,
                     double salario, int codigoSetor, Integer codigoResponsavel) {
        this.codigo = codigo;
        this.nome = nome;
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.cargo = cargo;
        this.salario = salario;
        this.codigoSetor = codigoSetor;
        this.codigoResponsavel = codigoResponsavel;
    }

    public Empregado(String nome, String cpf, LocalDate dataNascimento, String cargo,
                     double salario, int codigoSetor, Integer codigoResponsavel) {
        this(0, nome, cpf, dataNascimento, cargo, salario, codigoSetor, codigoResponsavel);
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public LocalDate getDataNascimento() { return dataNascimento; }
    public String getCargo() { return cargo; }
    public double getSalario() { return salario; }
    public int getCodigoSetor() { return codigoSetor; }
    public Integer getCodigoResponsavel() { return codigoResponsavel; }

    @Override
    public String toString() {
        return "[" + codigo + "] " + nome + " | " + cargo + " | " + String.format("R$ %,.2f", salario)
                + " | nasc. " + dataNascimento + " | setor " + codigoSetor
                + " | responsável " + (codigoResponsavel == null ? "-" : codigoResponsavel);
    }
}
