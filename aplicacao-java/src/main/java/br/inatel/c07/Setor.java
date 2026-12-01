package br.inatel.c07;

// Classe modelo: cada objeto Setor representa uma linha da tabela Setor.
public class Setor {

    private int codigo;
    private String nome;
    private String localizacao;
    private String descricao;     // opcional (pode ser null)
    private int codigoEmpresa;    // FK para Empresa (1:N)

    public Setor(int codigo, String nome, String localizacao, String descricao, int codigoEmpresa) {
        this.codigo = codigo;
        this.nome = nome;
        this.localizacao = localizacao;
        this.descricao = descricao;
        this.codigoEmpresa = codigoEmpresa;
    }

    public Setor(String nome, String localizacao, String descricao, int codigoEmpresa) {
        this(0, nome, localizacao, descricao, codigoEmpresa);
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getLocalizacao() { return localizacao; }
    public String getDescricao() { return descricao; }
    public int getCodigoEmpresa() { return codigoEmpresa; }

    @Override
    public String toString() {
        return "[" + codigo + "] " + nome + " - " + localizacao + " | empresa " + codigoEmpresa
                + " | " + (descricao == null ? "-" : descricao);
    }
}
