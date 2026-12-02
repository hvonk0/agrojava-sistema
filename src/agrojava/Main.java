package agrojava;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Path PASTA_DADOS = Paths.get("dados");
    private static final Path ARQUIVO_CHUVAS = PASTA_DADOS.resolve("historico_chuvas.csv");
    private static final Path ARQUIVO_TALHOES = PASTA_DADOS.resolve("mapa_umidade.csv");
    private static final Path ARQUIVO_RELATORIO = PASTA_DADOS.resolve("relatorio_fazenda.txt");

    private static final Scanner entrada = new Scanner(System.in);
    private static final HistoricoChuvas historico = new HistoricoChuvas(ARQUIVO_CHUVAS);
    private static final Fazenda fazenda = new Fazenda();

    public static void main(String[] args) {
        carregarDadosSalvos();
        menuPrincipal();
    }

    private static void carregarDadosSalvos() {
        try {
            if (fazenda.carregarMapaTalhoes(ARQUIVO_TALHOES)) {
                System.out.println("Mapa de umidade carregado de " + ARQUIVO_TALHOES);
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Não foi possível carregar o mapa salvo: " + e.getMessage());
        }
    }

    public static void menuPrincipal() {
        int opcao;
        do {
            System.out.println();
            System.out.println("========== AGROJAVA ==========");
            System.out.println("1) Cadastrar Dados");
            System.out.println("2) Exibir Mapa do Campo");
            System.out.println("3) Relatório de Alertas de Irrigação");
            System.out.println("4) Consultar Histórico de Chuvas");
            System.out.println("5) Semana Mais Chuvosa");
            System.out.println("6) Dashboard Climático");
            System.out.println("7) Relatório Gerencial da Fazenda");
            System.out.println("8) Exportar Relatório da Fazenda");
            System.out.println("0) Sair");
            opcao = lerInteiro("Escolha uma opção: ");
            System.out.println();

            switch (opcao) {
                case 1:
                    menuCadastro();
                    break;
                case 2:
                    exibirMapaCampo();
                    break;
                case 3:
                    gerarRelatorioIrrigacao();
                    break;
                case 4:
                    consultarHistoricoChuvas();
                    break;
                case 5:
                    mostrarSemanaMaisChuvosa();
                    break;
                case 6:
                    gerarDashboardClimatico();
                    break;
                case 7:
                    gerarRelatorioGerencial();
                    break;
                case 8:
                    exportarRelatorio();
                    break;
                case 0:
                    System.out.println("Até logo!");
                    break;
                default:
                    System.out.println("Opção inválida.");
            }
        } while (opcao != 0);
    }

    private static void menuCadastro() {
        System.out.println("----- CADASTRAR DADOS -----");
        System.out.println("1) Chuvas da semana");
        System.out.println("2) Umidade dos talhões");
        System.out.println("0) Voltar");
        int opcao = lerInteiro("Escolha uma opção: ");
        if (opcao == 1) {
            cadastrarChuvas();
        } else if (opcao == 2) {
            cadastrarTalhoes();
        } else if (opcao != 0) {
            System.out.println("Opção inválida.");
        }
    }

    public static void cadastrarChuvas() {
        String data = lerData("Data da semana (dd/mm/aaaa): ");
        double[] chuvas = new double[SemanaAgricola.DIAS.length];
        for (int dia = 0; dia < chuvas.length; dia++) {
            chuvas[dia] = lerNumero("Chuva de " + SemanaAgricola.DIAS[dia] + " (mm): ", 0, 1000);
        }

        SemanaAgricola semana = new SemanaAgricola(data, chuvas);
        int maisChuvoso = semana.indiceDiaMaisChuvoso();
        System.out.println();
        System.out.println("Média semanal: " + Formatador.decimal(semana.calcularMedia()) + " mm");
        System.out.println("Total da semana: " + Formatador.numero(semana.calcularTotal()) + " mm");
        System.out.println("Dia com mais chuva: " + SemanaAgricola.DIAS[maisChuvoso]
                + " (" + Formatador.numero(chuvas[maisChuvoso]) + " mm)");

        salvarHistoricoChuvas(semana);
    }

    public static void salvarHistoricoChuvas(SemanaAgricola semana) {
        try {
            historico.salvarHistoricoChuvas(semana);
            System.out.println("Semana gravada em " + ARQUIVO_CHUVAS);
        } catch (IOException e) {
            System.out.println("Erro ao gravar o histórico: " + e.getMessage());
        }
    }

    public static void consultarHistoricoChuvas() {
        List<SemanaAgricola> semanas = carregarHistorico();
        if (semanas == null) {
            return;
        }
        if (semanas.isEmpty()) {
            System.out.println("Nenhuma semana cadastrada.");
            return;
        }
        System.out.println("===== HISTÓRICO DE CHUVAS =====");
        for (SemanaAgricola semana : semanas) {
            System.out.println("Semana: " + semana.getData());
            System.out.println("Média: " + Formatador.numero(semana.calcularMedia()) + " mm");
            System.out.println("Total: " + Formatador.numero(semana.calcularTotal()) + " mm");
            System.out.println();
        }
    }

    public static void mostrarSemanaMaisChuvosa() {
        List<SemanaAgricola> semanas = carregarHistorico();
        if (semanas == null) {
            return;
        }
        SemanaAgricola maior = HistoricoChuvas.semanaMaisChuvosa(semanas);
        if (maior == null) {
            System.out.println("Nenhuma semana cadastrada.");
            return;
        }
        System.out.println("Semana mais chuvosa:");
        System.out.println(maior.getData());
        System.out.println("Total:");
        System.out.println(Formatador.numero(maior.calcularTotal()) + " mm");
    }

    public static void gerarDashboardClimatico() {
        List<SemanaAgricola> semanas = carregarHistorico();
        if (semanas != null) {
            System.out.print(HistoricoChuvas.gerarDashboardClimatico(semanas));
        }
    }

    private static List<SemanaAgricola> carregarHistorico() {
        try {
            return historico.consultarHistoricoChuvas();
        } catch (IOException | RuntimeException e) {
            System.out.println("Erro ao ler o histórico: " + e.getMessage());
            return null;
        }
    }

    public static void cadastrarTalhoes() {
        System.out.println("Informe a umidade (%) de cada talhão:");
        for (int linha = 0; linha < Fazenda.LINHAS; linha++) {
            for (int coluna = 0; coluna < Fazenda.COLUNAS; coluna++) {
                String nome = Fazenda.nomeTalhao(linha, coluna);
                fazenda.definirUmidade(linha, coluna, lerNumero("Talhão " + nome + ": ", 0, 100));
            }
        }
        fazenda.marcarComoCadastrada();

        System.out.println();
        System.out.print(fazenda.exibirMapa());
        List<String> secos = fazenda.talhoesAbaixoDoLimite();
        if (secos.isEmpty()) {
            System.out.println("Nenhum talhão abaixo de 30% de umidade.");
        } else {
            System.out.println("ALERTA! Talhões que precisam de irrigação: " + String.join(", ", secos));
        }

        salvarMapaTalhoes();
    }

    public static void salvarMapaTalhoes() {
        try {
            fazenda.salvarMapaTalhoes(ARQUIVO_TALHOES);
            System.out.println("Mapa gravado em " + ARQUIVO_TALHOES);
        } catch (IOException e) {
            System.out.println("Erro ao gravar o mapa: " + e.getMessage());
        }
    }

    private static boolean verificarTalhoesCadastrados() {
        if (!fazenda.isCadastrada()) {
            System.out.println("Nenhum talhão cadastrado. Use a opção 1 primeiro.");
            return false;
        }
        return true;
    }

    public static void exibirMapaCampo() {
        if (verificarTalhoesCadastrados()) {
            System.out.print(fazenda.exibirMapa());
        }
    }

    public static void gerarRelatorioIrrigacao() {
        if (verificarTalhoesCadastrados()) {
            System.out.print(fazenda.gerarRelatorioIrrigacao());
        }
    }

    public static void gerarRelatorioGerencial() {
        if (verificarTalhoesCadastrados()) {
            System.out.print(fazenda.gerarRelatorioGerencial(null));
        }
    }

    public static void exportarRelatorio() {
        if (!verificarTalhoesCadastrados()) {
            return;
        }
        try {
            fazenda.exportarRelatorio(ARQUIVO_RELATORIO, LocalDate.now().format(FORMATO_DATA));
            System.out.println("Relatório exportado para " + ARQUIVO_RELATORIO);
        } catch (IOException e) {
            System.out.println("Erro ao exportar o relatório: " + e.getMessage());
        }
    }

    private static String lerLinha(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine()) {
            System.out.println();
            System.out.println("Entrada encerrada.");
            System.exit(0);
        }
        return entrada.nextLine().trim();
    }

    private static int lerInteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerLinha(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private static double lerNumero(String mensagem, double minimo, double maximo) {
        while (true) {
            try {
                double valor = Formatador.converterNumero(lerLinha(mensagem));
                if (valor >= minimo && valor <= maximo) {
                    return valor;
                }
                System.out.println("Digite um valor entre " + Formatador.numero(minimo)
                        + " e " + Formatador.numero(maximo) + ".");
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }

    private static String lerData(String mensagem) {
        while (true) {
            String texto = lerLinha(mensagem);
            try {
                return LocalDate.parse(texto, FORMATO_DATA).format(FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dd/mm/aaaa.");
            }
        }
    }
}
