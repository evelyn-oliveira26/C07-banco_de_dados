package br.inatel.c07;

import java.time.LocalDate;

// Classe modelo: cada objeto Producao representa uma linha da tabela Producao.
public class Producao {

    private int codigo;
    private LocalDate data;
    private int quantidadeProduzida;   // preenchida pelo trigger do banco (soma dos itens)
    private String turno;
    private int codigoSetor;           // FK para Setor (1:N)

    public Producao(int codigo, LocalDate data, int quantidadeProduzida, String turno, int codigoSetor) {
        this.codigo = codigo;
        this.data = data;
        this.quantidadeProduzida = quantidadeProduzida;
        this.turno = turno;
        this.codigoSetor = codigoSetor;
    }

    // Ao INSERIR, a quantidade começa em 0: quem preenche é o trigger,
    // quando os produtos são adicionados em Detalhe_Producao.
    public Producao(LocalDate data, String turno, int codigoSetor) {
        this(0, data, 0, turno, codigoSetor);
    }

    public int getCodigo() { return codigo; }
    public LocalDate getData() { return data; }
    public int getQuantidadeProduzida() { return quantidadeProduzida; }
    public String getTurno() { return turno; }
    public int getCodigoSetor() { return codigoSetor; }

    @Override
    public String toString() {
        return "[" + codigo + "] " + data + " - " + turno + " | setor " + codigoSetor
                + " | " + quantidadeProduzida + " unidades";
    }
}
