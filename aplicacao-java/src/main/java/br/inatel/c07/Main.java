package br.inatel.c07;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

// Menu interativo do sistema. Cada opção chama um método de um DAO,
// e é o DAO que executa o SQL no banco trabalho_bd.
public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static final EmpresaDAO empresaDAO = new EmpresaDAO();
    private static final SetorDAO setorDAO = new SetorDAO();
    private static final EmpregadoDAO empregadoDAO = new EmpregadoDAO();
    private static final ProdutoDAO produtoDAO = new ProdutoDAO();
    private static final ProducaoDAO producaoDAO = new ProducaoDAO();
    private static final ProjetoDAO projetoDAO = new ProjetoDAO();
    private static final ConsultaDAO consultaDAO = new ConsultaDAO();

    public static void main(String[] args) {
        System.out.println("=== Sistema de Gerenciamento Industrial (Java + MySQL) ===");
        if (!consultaDAO.testarConexao()) {
            System.out.println("Confira se o MySQL está ligado, se o script trabalho_bd.sql foi executado "
                    + "e se a senha em ConnectionDAO.java está certa.");
            return;
        }
        System.out.println("Conectado ao banco trabalho_bd.");

        int opcao;
        do {
            System.out.println("\n========== MENU PRINCIPAL ==========");
            System.out.println("1 - Empresas");
            System.out.println("2 - Setores");
            System.out.println("3 - Empregados");
            System.out.println("4 - Produtos");
            System.out.println("5 - Produções");
            System.out.println("6 - Projetos");
            System.out.println("7 - Consultas com JOIN");
            System.out.println("0 - Sair");
            opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> menuEmpresas();
                case 2 -> menuSetores();
                case 3 -> menuEmpregados();
                case 4 -> menuProdutos();
                case 5 -> menuProducoes();
                case 6 -> menuProjetos();
                case 7 -> menuConsultas();
                case 0 -> System.out.println("Até logo!");
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ===================== EMPRESAS =====================
    private static void menuEmpresas() {
        int opcao;
        do {
            System.out.println("\n---------- EMPRESAS ----------");
            System.out.println("1 - Listar todas");
            System.out.println("2 - Buscar por nome");
            System.out.println("3 - Cadastrar");
            System.out.println("4 - Atualizar (por código)");
            System.out.println("5 - Remover (por código)");
            System.out.println("0 - Voltar");
            opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> mostrar(empresaDAO.listarTodas());
                case 2 -> mostrar(empresaDAO.buscarPorNome(lerTexto("Parte do nome")));
                case 3 -> {
                    Empresa nova = new Empresa(
                            lerTexto("Nome"),
                            lerTexto("CNPJ (14 dígitos)"),
                            lerTexto("Endereço"),
                            lerTextoOpcional("Telefone (Enter = sem telefone)"));
                    resultado(empresaDAO.inserir(nova), "Empresa cadastrada.");
                }
                case 4 -> {
                    Empresa atual = empresaDAO.buscarPorCodigo(lerInt("Código da empresa"));
                    if (encontrou(atual)) {
                        Empresa nova = new Empresa(atual.getCodigo(),
                                lerTexto("Nome", atual.getNome()),
                                lerTexto("CNPJ", atual.getCnpj()),
                                lerTexto("Endereço", atual.getEndereco()),
                                lerTexto("Telefone", atual.getTelefone()));
                        resultado(empresaDAO.atualizar(nova), "Empresa atualizada.");
                    }
                }
                case 5 -> {
                    Empresa atual = empresaDAO.buscarPorCodigo(lerInt("Código da empresa"));
                    if (encontrou(atual) && confirmar("Remover " + atual.getNome() + "?")) {
                        resultado(empresaDAO.remover(atual.getCodigo()), "Empresa removida.");
                    }
                }
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ===================== SETORES =====================
    private static void menuSetores() {
        int opcao;
        do {
            System.out.println("\n---------- SETORES ----------");
            System.out.println("1 - Listar todos");
            System.out.println("2 - Buscar por nome");
            System.out.println("3 - Buscar por empresa");
            System.out.println("4 - Cadastrar");
            System.out.println("5 - Atualizar (por código)");
            System.out.println("6 - Remover (por código)");
            System.out.println("0 - Voltar");
            opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> mostrar(setorDAO.listarTodos());
                case 2 -> mostrar(setorDAO.buscarPorNome(lerTexto("Parte do nome")));
                case 3 -> mostrar(setorDAO.buscarPorEmpresa(lerInt("Código da empresa")));
                case 4 -> {
                    Setor novo = new Setor(
                            lerTexto("Nome"),
                            lerTexto("Localização"),
                            lerTextoOpcional("Descrição (Enter = sem descrição)"),
                            lerInt("Código da empresa"));
                    resultado(setorDAO.inserir(novo), "Setor cadastrado.");
                }
                case 5 -> {
                    Setor atual = setorDAO.buscarPorCodigo(lerInt("Código do setor"));
                    if (encontrou(atual)) {
                        Setor novo = new Setor(atual.getCodigo(),
                                lerTexto("Nome", atual.getNome()),
                                lerTexto("Localização", atual.getLocalizacao()),
                                lerTexto("Descrição", atual.getDescricao()),
                                lerInt("Código da empresa", atual.getCodigoEmpresa()));
                        resultado(setorDAO.atualizar(novo), "Setor atualizado.");
                    }
                }
                case 6 -> {
                    Setor atual = setorDAO.buscarPorCodigo(lerInt("Código do setor"));
                    if (encontrou(atual) && confirmar("Remover " + atual.getNome() + "?")) {
                        resultado(setorDAO.remover(atual.getCodigo()), "Setor removido.");
                    }
                }
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ===================== EMPREGADOS =====================
    private static void menuEmpregados() {
        int opcao;
        do {
            System.out.println("\n---------- EMPREGADOS ----------");
            System.out.println("1 - Listar todos");
            System.out.println("2 - Buscar por nome");
            System.out.println("3 - Buscar por cargo");
            System.out.println("4 - Buscar por setor");
            System.out.println("5 - Cadastrar");
            System.out.println("6 - Atualizar (por código)");
            System.out.println("7 - Reajustar o salário de todos (sem filtro)");
            System.out.println("8 - Remover (por código)");
            System.out.println("0 - Voltar");
            opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> mostrar(empregadoDAO.listarTodos());
                case 2 -> mostrar(empregadoDAO.buscarPorNome(lerTexto("Parte do nome")));
                case 3 -> mostrar(empregadoDAO.buscarPorCargo(lerTexto("Parte do cargo")));
                case 4 -> mostrar(empregadoDAO.buscarPorSetor(lerInt("Código do setor")));
                case 5 -> {
                    Empregado novo = new Empregado(
                            lerTexto("Nome"),
                            lerTexto("CPF (11 dígitos)"),
                            lerData("Data de nascimento (AAAA-MM-DD)"),
                            lerTexto("Cargo"),
                            lerDouble("Salário"),
                            lerInt("Código do setor"),
                            lerResponsavel("Código do responsável (0 = nenhum)", null));
                    resultado(empregadoDAO.inserir(novo), "Empregado cadastrado.");
                }
                case 6 -> {
                    Empregado atual = empregadoDAO.buscarPorCodigo(lerInt("Código do empregado"));
                    if (encontrou(atual)) {
                        Empregado novo = new Empregado(atual.getCodigo(),
                                lerTexto("Nome", atual.getNome()),
                                lerTexto("CPF", atual.getCpf()),
                                lerData("Data de nascimento (AAAA-MM-DD)", atual.getDataNascimento()),
                                lerTexto("Cargo", atual.getCargo()),
                                lerDouble("Salário", atual.getSalario()),
                                lerInt("Código do setor", atual.getCodigoSetor()),
                                lerResponsavel("Código do responsável (0 = nenhum)", atual.getCodigoResponsavel()));
                        resultado(empregadoDAO.atualizar(novo), "Empregado atualizado.");
                    }
                }
                case 7 -> {
                    double percentual = lerDouble("Percentual de reajuste (ex.: 5 para 5%)");
                    if (confirmar("Aplicar " + percentual + "% no salário de TODOS os empregados?")) {
                        int linhas = empregadoDAO.reajustarTodosSalarios(percentual);
                        System.out.println(linhas + " empregado(s) com salário reajustado.");
                    }
                }
                case 8 -> {
                    Empregado atual = empregadoDAO.buscarPorCodigo(lerInt("Código do empregado"));
                    if (encontrou(atual) && confirmar("Remover " + atual.getNome() + "?")) {
                        resultado(empregadoDAO.remover(atual.getCodigo()), "Empregado removido.");
                    }
                }
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ===================== PRODUTOS =====================
    private static void menuProdutos() {
        int opcao;
        do {
            System.out.println("\n---------- PRODUTOS ----------");
            System.out.println("1 - Listar todos");
            System.out.println("2 - Buscar por nome");
            System.out.println("3 - Buscar por categoria");
            System.out.println("4 - Cadastrar");
            System.out.println("5 - Atualizar (por código)");
            System.out.println("6 - Reajustar o valor de todos (sem filtro)");
            System.out.println("7 - Remover (por código)");
            System.out.println("0 - Voltar");
            opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> mostrar(produtoDAO.listarTodos());
                case 2 -> mostrar(produtoDAO.buscarPorNome(lerTexto("Parte do nome")));
                case 3 -> mostrar(produtoDAO.buscarPorCategoria(lerTexto("Categoria")));
                case 4 -> {
                    Produto novo = new Produto(
                            lerTexto("Nome"),
                            lerTextoOpcional("Descrição (Enter = sem descrição)"),
                            lerTexto("Categoria"),
                            lerDouble("Valor"));
                    resultado(produtoDAO.inserir(novo), "Produto cadastrado.");
                }
                case 5 -> {
                    Produto atual = produtoDAO.buscarPorCodigo(lerInt("Código do produto"));
                    if (encontrou(atual)) {
                        Produto novo = new Produto(atual.getCodigo(),
                                lerTexto("Nome", atual.getNome()),
                                lerTexto("Descrição", atual.getDescricao()),
                                lerTexto("Categoria", atual.getCategoria()),
                                lerDouble("Valor", atual.getValor()));
                        resultado(produtoDAO.atualizar(novo), "Produto atualizado.");
                    }
                }
                case 6 -> {
                    double percentual = lerDouble("Percentual de reajuste (ex.: 10 para 10%)");
                    if (confirmar("Aplicar " + percentual + "% no valor de TODOS os produtos?")) {
                        int linhas = produtoDAO.reajustarTodosValores(percentual);
                        System.out.println(linhas + " produto(s) com valor reajustado.");
                    }
                }
                case 7 -> {
                    Produto atual = produtoDAO.buscarPorCodigo(lerInt("Código do produto"));
                    if (encontrou(atual) && confirmar("Remover " + atual.getNome() + "?")) {
                        resultado(produtoDAO.remover(atual.getCodigo()), "Produto removido.");
                    }
                }
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ===================== PRODUÇÕES =====================
    private static void menuProducoes() {
        int opcao;
        do {
            System.out.println("\n---------- PRODUÇÕES ----------");
            System.out.println("1 - Listar todas");
            System.out.println("2 - Buscar por data");
            System.out.println("3 - Buscar por setor");
            System.out.println("4 - Cadastrar");
            System.out.println("5 - Atualizar (por código)");
            System.out.println("6 - Remover (por código)");
            System.out.println("7 - Ver os produtos de uma produção");
            System.out.println("8 - Adicionar produto a uma produção");
            System.out.println("9 - Remover produto de uma produção");
            System.out.println("0 - Voltar");
            opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> mostrar(producaoDAO.listarTodas());
                case 2 -> mostrar(producaoDAO.buscarPorData(lerData("Data (AAAA-MM-DD)")));
                case 3 -> mostrar(producaoDAO.buscarPorSetor(lerInt("Código do setor")));
                case 4 -> {
                    Producao nova = new Producao(
                            lerData("Data (AAAA-MM-DD)"),
                            lerTexto("Turno"),
                            lerInt("Código do setor"));
                    resultado(producaoDAO.inserir(nova),
                            "Produção cadastrada com 0 unidades. Adicione os produtos na opção 8.");
                }
                case 5 -> {
                    Producao atual = producaoDAO.buscarPorCodigo(lerInt("Código da produção"));
                    if (encontrou(atual)) {
                        Producao nova = new Producao(atual.getCodigo(),
                                lerData("Data (AAAA-MM-DD)", atual.getData()),
                                atual.getQuantidadeProduzida(),
                                lerTexto("Turno", atual.getTurno()),
                                lerInt("Código do setor", atual.getCodigoSetor()));
                        resultado(producaoDAO.atualizar(nova), "Produção atualizada.");
                    }
                }
                case 6 -> {
                    Producao atual = producaoDAO.buscarPorCodigo(lerInt("Código da produção"));
                    if (encontrou(atual) && confirmar("Remover a produção " + atual.getCodigo() + "?")) {
                        resultado(producaoDAO.remover(atual.getCodigo()), "Produção removida.");
                    }
                }
                case 7 -> mostrar(producaoDAO.listarProdutos(lerInt("Código da produção")));
                case 8 -> {
                    int codigoProducao = lerInt("Código da produção");
                    int codigoProduto = lerInt("Código do produto");
                    int quantidade = lerInt("Quantidade");
                    if (producaoDAO.adicionarProduto(codigoProducao, codigoProduto, quantidade)) {
                        System.out.println("Produto adicionado. Total atualizado pelo trigger:");
                        System.out.println("  " + producaoDAO.buscarPorCodigo(codigoProducao));
                    }
                }
                case 9 -> {
                    int codigoProducao = lerInt("Código da produção");
                    int codigoProduto = lerInt("Código do produto");
                    if (producaoDAO.removerProduto(codigoProducao, codigoProduto)) {
                        System.out.println("Produto removido. Total atualizado pelo trigger:");
                        System.out.println("  " + producaoDAO.buscarPorCodigo(codigoProducao));
                    } else {
                        System.out.println("Esse produto não está nessa produção.");
                    }
                }
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ===================== PROJETOS =====================
    private static void menuProjetos() {
        int opcao;
        do {
            System.out.println("\n---------- PROJETOS ----------");
            System.out.println("1 - Listar todos");
            System.out.println("2 - Buscar por nome");
            System.out.println("3 - Buscar por empresa");
            System.out.println("4 - Cadastrar");
            System.out.println("5 - Atualizar (por código)");
            System.out.println("6 - Remover (por código)");
            System.out.println("7 - Ver os participantes de um projeto");
            System.out.println("8 - Adicionar participante a um projeto");
            System.out.println("9 - Remover participante de um projeto");
            System.out.println("0 - Voltar");
            opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> mostrar(projetoDAO.listarTodos());
                case 2 -> mostrar(projetoDAO.buscarPorNome(lerTexto("Parte do nome")));
                case 3 -> mostrar(projetoDAO.buscarPorEmpresa(lerInt("Código da empresa")));
                case 4 -> {
                    Projeto novo = new Projeto(
                            lerTexto("Nome"),
                            lerTextoOpcional("Descrição (Enter = sem descrição)"),
                            lerData("Data de início (AAAA-MM-DD)"),
                            lerData("Data de término (AAAA-MM-DD)"),
                            lerDouble("Orçamento"),
                            lerInt("Código da empresa"),
                            lerInt("Código do produto principal"));
                    resultado(projetoDAO.inserir(novo), "Projeto cadastrado.");
                }
                case 5 -> {
                    Projeto atual = projetoDAO.buscarPorCodigo(lerInt("Código do projeto"));
                    if (encontrou(atual)) {
                        Projeto novo = new Projeto(atual.getCodigo(),
                                lerTexto("Nome", atual.getNome()),
                                lerTexto("Descrição", atual.getDescricao()),
                                lerData("Data de início (AAAA-MM-DD)", atual.getDataInicio()),
                                lerData("Data de término (AAAA-MM-DD)", atual.getDataTermino()),
                                lerDouble("Orçamento", atual.getOrcamento()),
                                lerInt("Código da empresa", atual.getCodigoEmpresa()),
                                lerInt("Código do produto principal", atual.getCodigoProduto()));
                        resultado(projetoDAO.atualizar(novo), "Projeto atualizado.");
                    }
                }
                case 6 -> {
                    Projeto atual = projetoDAO.buscarPorCodigo(lerInt("Código do projeto"));
                    if (encontrou(atual) && confirmar("Remover " + atual.getNome() + "?")) {
                        resultado(projetoDAO.remover(atual.getCodigo()), "Projeto removido.");
                    }
                }
                case 7 -> mostrar(projetoDAO.listarParticipantes(lerInt("Código do projeto")));
                case 8 -> resultado(projetoDAO.adicionarParticipante(
                        lerInt("Código do projeto"), lerInt("Código do empregado")), "Participante adicionado.");
                case 9 -> {
                    if (projetoDAO.removerParticipante(lerInt("Código do projeto"), lerInt("Código do empregado"))) {
                        System.out.println("Participante removido.");
                    } else {
                        System.out.println("Esse empregado não participa desse projeto.");
                    }
                }
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ===================== CONSULTAS COM JOIN =====================
    private static void menuConsultas() {
        int opcao;
        do {
            System.out.println("\n---------- CONSULTAS COM JOIN ----------");
            System.out.println("1 - (1:N) Empregados com setor, empresa e responsável");
            System.out.println("2 - (1:1) Produtos e o projeto de cada um");
            System.out.println("3 - (N:M) Participantes de cada projeto");
            System.out.println("4 - (N:M) Total fabricado de cada produto");
            System.out.println("5 - Resumo das produções (view resumo_producao)");
            System.out.println("0 - Voltar");
            opcao = lerInt("Opção");
            switch (opcao) {
                case 1 -> mostrar(consultaDAO.empregadosPorSetorEEmpresa());
                case 2 -> mostrar(consultaDAO.produtosEProjetos());
                case 3 -> mostrar(consultaDAO.participantesDosProjetos());
                case 4 -> mostrar(consultaDAO.totalFabricadoPorProduto());
                case 5 -> mostrar(consultaDAO.resumoProducao());
                case 0 -> { }
                default -> System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    // ===================== FUNÇÕES DE APOIO =====================

    private static void mostrar(List<?> registros) {
        if (registros.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
            return;
        }
        for (Object registro : registros) {
            System.out.println("  " + registro);
        }
        System.out.println("(" + registros.size() + " registro(s))");
    }

    private static boolean encontrou(Object registro) {
        if (registro == null) {
            System.out.println("Registro não encontrado.");
            return false;
        }
        System.out.println("Atual: " + registro);
        return true;
    }

    private static void resultado(boolean deuCerto, String mensagem) {
        System.out.println(deuCerto ? mensagem : "Operação não realizada.");
    }

    private static boolean confirmar(String pergunta) {
        boolean confirmou = lerLinha(pergunta + " (s/n): ").trim().equalsIgnoreCase("s");
        if (!confirmou) {
            System.out.println("Operação cancelada.");
        }
        return confirmou;
    }

    private static String lerLinha(String prompt) {
        System.out.print(prompt);
        if (!sc.hasNextLine()) {
            System.exit(0);
        }
        return sc.nextLine();
    }

    // Texto obrigatório
    private static String lerTexto(String rotulo) {
        while (true) {
            String valor = lerLinha(rotulo + ": ").trim();
            if (!valor.isEmpty()) return valor;
            System.out.println("Campo obrigatório.");
        }
    }

    // Texto opcional: Enter devolve null (NULL no banco)
    private static String lerTextoOpcional(String rotulo) {
        String valor = lerLinha(rotulo + ": ").trim();
        return valor.isEmpty() ? null : valor;
    }

    // Na atualização: Enter mantém o valor atual
    private static String lerTexto(String rotulo, String atual) {
        String valor = lerLinha(rotulo + " [" + (atual == null ? "" : atual) + "]: ").trim();
        return valor.isEmpty() ? atual : valor;
    }

    private static int lerInt(String rotulo) {
        while (true) {
            try {
                return Integer.parseInt(lerLinha(rotulo + ": ").trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private static int lerInt(String rotulo, int atual) {
        while (true) {
            String valor = lerLinha(rotulo + " [" + atual + "]: ").trim();
            if (valor.isEmpty()) return atual;
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private static double lerDouble(String rotulo) {
        while (true) {
            try {
                return Double.parseDouble(lerLinha(rotulo + ": ").trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número (ex.: 1500.50).");
            }
        }
    }

    private static double lerDouble(String rotulo, double atual) {
        while (true) {
            String valor = lerLinha(rotulo + " [" + atual + "]: ").trim();
            if (valor.isEmpty()) return atual;
            try {
                return Double.parseDouble(valor.replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número (ex.: 1500.50).");
            }
        }
    }

    private static LocalDate lerData(String rotulo) {
        while (true) {
            try {
                return LocalDate.parse(lerLinha(rotulo + ": ").trim());
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato AAAA-MM-DD.");
            }
        }
    }

    private static LocalDate lerData(String rotulo, LocalDate atual) {
        while (true) {
            String valor = lerLinha(rotulo + " [" + atual + "]: ").trim();
            if (valor.isEmpty()) return atual;
            try {
                return LocalDate.parse(valor);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato AAAA-MM-DD.");
            }
        }
    }

    // Responsável é opcional: 0 vira null (NULL no banco). Na atualização, Enter mantém o atual.
    private static Integer lerResponsavel(String rotulo, Integer atual) {
        while (true) {
            String valor = lerLinha(rotulo + " [" + (atual == null ? 0 : atual) + "]: ").trim();
            if (valor.isEmpty()) return atual;
            try {
                int codigo = Integer.parseInt(valor);
                return codigo == 0 ? null : codigo;
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }
}
