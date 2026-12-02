package agrojava;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TestesAgroJava {
    private static int aprovados = 0;
    private static int reprovados = 0;

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            aprovados++;
            System.out.println("[OK]     " + descricao);
        } else {
            reprovados++;
            System.out.println("[FALHOU] " + descricao);
        }
    }

    private static boolean quase(double a, double b) {
        return Math.abs(a - b) < 0.01;
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("agrojava-testes");

        SemanaAgricola semana = new SemanaAgricola("10/11/2026", new double[]{10, 12, 0, 5, 20, 15, 8});
        verificar("RF01 média semanal = 10", quase(semana.calcularMedia(), 10));
        verificar("RF01 dia mais chuvoso = Sexta-feira", SemanaAgricola.DIAS[semana.indiceDiaMaisChuvoso()].equals("Sexta-feira"));
        verificar("RF04 total = 70", quase(semana.calcularTotal(), 70));
        verificar("RF04 linha CSV igual ao exemplo",
                semana.paraCsv().equals("10/11/2026,10,12,0,5,20,15,8,10.0,70"));

        Path arquivoChuvas = pasta.resolve("historico_chuvas.csv");
        HistoricoChuvas historico = new HistoricoChuvas(arquivoChuvas);
        historico.salvarHistoricoChuvas(semana);
        historico.salvarHistoricoChuvas(new SemanaAgricola("17/11/2026", new double[]{5, 5, 5, 5, 5, 3, 2}));
        historico.salvarHistoricoChuvas(new SemanaAgricola("24/11/2026", new double[]{30, 20, 10, 20, 15, 15, 10}));
        List<String> linhas = Files.readAllLines(arquivoChuvas, StandardCharsets.UTF_8);
        verificar("RF04 cabeçalho gravado uma única vez", linhas.get(0).equals(SemanaAgricola.CABECALHO_CSV) && linhas.size() == 4);
        verificar("RF04 registros acrescentados sem sobrescrever", linhas.get(1).startsWith("10/11/2026"));

        List<SemanaAgricola> semanas = new HistoricoChuvas(arquivoChuvas).consultarHistoricoChuvas();
        verificar("RF05 lê todos os registros após reiniciar", semanas.size() == 3);
        verificar("RF05 ignora o cabeçalho", semanas.get(0).getData().equals("10/11/2026"));

        SemanaAgricola chuvosa = HistoricoChuvas.semanaMaisChuvosa(semanas);
        verificar("RF06 semana mais chuvosa = 24/11/2026 (120 mm)",
                chuvosa.getData().equals("24/11/2026") && quase(chuvosa.calcularTotal(), 120));

        verificar("RF07 semana mais seca = 17/11/2026", HistoricoChuvas.semanaMaisSeca(semanas).getData().equals("17/11/2026"));
        verificar("RF07 volume acumulado = 220 mm", quase(HistoricoChuvas.volumeAcumulado(semanas), 220));
        verificar("RF07 média geral = 73.3 mm", quase(HistoricoChuvas.mediaGeral(semanas), 73.33));
        verificar("RF07 dashboard mostra a quantidade de semanas",
                HistoricoChuvas.gerarDashboardClimatico(semanas).contains("Semanas cadastradas: 3"));

        verificar("RF02 nome do primeiro talhão = A1", Fazenda.nomeTalhao(0, 0).equals("A1"));
        verificar("RF02 nome do último talhão = D4", Fazenda.nomeTalhao(3, 3).equals("D4"));

        verificar("RF09 18% = Crítico", Fazenda.classificarTalhao(18).equals(Fazenda.CRITICO));
        verificar("RF09 25% = Atenção", Fazenda.classificarTalhao(25).equals(Fazenda.ATENCAO));
        verificar("RF09 30% = Atenção", Fazenda.classificarTalhao(30).equals(Fazenda.ATENCAO));
        verificar("RF09 40% = Adequado", Fazenda.classificarTalhao(40).equals(Fazenda.ADEQUADO));

        double[][] valores = {
                {45, 22, 38, 50},
                {60, 25, 40, 35},
                {33, 14, 55, 18},
                {42, 37, 48, 85}
        };
        Fazenda fazenda = new Fazenda();
        for (int linha = 0; linha < Fazenda.LINHAS; linha++) {
            for (int coluna = 0; coluna < Fazenda.COLUNAS; coluna++) {
                fazenda.definirUmidade(linha, coluna, valores[linha][coluna]);
            }
        }
        fazenda.marcarComoCadastrada();

        verificar("RF02 alerta os talhões abaixo de 30%", fazenda.talhoesAbaixoDoLimite().size() == 4);
        verificar("RF02 mapa exibe as linhas A a D", fazenda.exibirMapa().contains("  D  "));

        boolean recusou = false;
        try {
            fazenda.definirUmidade(0, 0, 120);
        } catch (IllegalArgumentException e) {
            recusou = true;
        }
        verificar("RF02 recusa umidade acima de 100%", recusou);

        String alertas = fazenda.gerarRelatorioIrrigacao();
        verificar("RF10 mostra apenas talhões que precisam de ação",
                alertas.contains("C2 - Crítico") && alertas.contains("A2 - Atenção") && !alertas.contains("A1 -"));
        verificar("RF10 exibe o total de alertas", alertas.contains("Total de alertas: 4"));

        String gerencial = fazenda.gerarRelatorioGerencial(null);
        verificar("RF11 talhões críticos = 2", gerencial.contains("Talhoes Criticos: 2"));
        verificar("RF11 talhões adequados = 12", gerencial.contains("Talhoes Adequados: 12"));
        verificar("RF11 necessidade de irrigação = 25%", gerencial.contains("Necessidade de Irrigacao:\n25%"));
        verificar("RF11 talhão mais seco = C2 - 14%", gerencial.contains("C2 - 14%"));
        verificar("RF11 talhão mais úmido = D4 - 85%", gerencial.contains("D4 - 85%"));

        fazenda.definirUmidade(0, 0, 10);
        verificar("RF11 indicadores atualizam a cada cadastro",
                fazenda.gerarRelatorioGerencial(null).contains("Talhoes Criticos: 3"));
        fazenda.definirUmidade(0, 0, 45);

        Path arquivoMapa = pasta.resolve("sub").resolve("mapa_umidade.csv");
        fazenda.salvarMapaTalhoes(arquivoMapa);
        List<String> mapa = Files.readAllLines(arquivoMapa, StandardCharsets.UTF_8);
        verificar("RF08 arquivo criado automaticamente com os 16 talhões", mapa.size() == 17);
        verificar("RF09 todo talhão salvo com status", mapa.get(1).equals("A1,45,Adequado") && mapa.get(13).equals("D1,42,Adequado"));

        Fazenda recarregada = new Fazenda();
        recarregada.carregarMapaTalhoes(arquivoMapa);
        verificar("RF08 mapa recarregado igual ao salvo",
                recarregada.isCadastrada() && quase(recarregada.getUmidade(2, 1), 14) && quase(recarregada.getUmidade(3, 3), 85));

        Path arquivoRelatorio = pasta.resolve("relatorio_fazenda.txt");
        fazenda.exportarRelatorio(arquivoRelatorio, "17/11/2026");
        String conteudo = new String(Files.readAllBytes(arquivoRelatorio), StandardCharsets.UTF_8);
        verificar("RF12 relatório exportado com data",
                conteudo.startsWith("===== RELATORIO DA FAZENDA =====") && conteudo.contains("Data: 17/11/2026"));

        System.out.println();
        System.out.println("Resultado: " + aprovados + " aprovados, " + reprovados + " reprovados.");
        if (reprovados > 0) {
            System.exit(1);
        }
    }
}
