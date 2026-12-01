package br.inatel.c07;

// Classe modelo: cada objeto Empresa representa uma linha da tabela Empresa.
public class Empresa {

    private int codigo;
    private String nome;
    private String cnpj;
    private String endereco;
    private String telefone;      // opcional (pode ser null)

    // Construtor usado ao LER do banco (já temos o código)
    public Empresa(int codigo, String nome, String cnpj, String endereco, String telefone) {
        this.codigo = codigo;
        this.nome = nome;
        this.cnpj = cnpj;
        this.endereco = endereco;
        this.telefone = telefone;
    }

    // Construtor usado ao INSERIR (o código é gerado pelo AUTO_INCREMENT)
    public Empresa(String nome, String cnpj, String endereco, String telefone) {
        this(0, nome, cnpj, endereco, telefone);
    }

    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getCnpj() { return cnpj; }
    public String getEndereco() { return endereco; }
    public String getTelefone() { return telefone; }

    @Override
    public String toString() {
        return "[" + codigo + "] " + nome + " | CNPJ " + cnpj + " | " + endereco
                + " | Tel: " + (telefone == null ? "-" : telefone);
    }
}
