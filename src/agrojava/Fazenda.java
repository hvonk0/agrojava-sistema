package agrojava;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Fazenda {
    public static final int LINHAS = 4;
    public static final int COLUNAS = 4;
    public static final double LIMITE_IRRIGACAO = 30.0;
    public static final String CRITICO = "Crítico";
    public static final String ATENCAO = "Atenção";
    public static final String ADEQUADO = "Adequado";
    public static final String CABECALHO_CSV = "talhao,umidade,status";

    private final double[][] umidade = new double[LINHAS][COLUNAS];
    private boolean cadastrada = false;

    public static String nomeTalhao(int linha, int coluna) {
        return (char) ('A' + linha) + String.valueOf(coluna + 1);
    }

    public static String classificarTalhao(double umidade) {
        if (umidade < 20) {
            return CRITICO;
        }
        if (umidade <= 30) {
            return ATENCAO;
        }
        return ADEQUADO;
    }

    public void definirUmidade(int linha, int coluna, double valor) {
        if (valor < 0 || valor > 100) {
            throw new IllegalArgumentException("A umidade deve estar entre 0 e 100%.");
        }
        umidade[linha][coluna] = valor;
    }

    public double getUmidade(int linha, int coluna) {
        return umidade[linha][coluna];
    }

    public void marcarComoCadastrada() {
        cadastrada = true;
    }

    public boolean isCadastrada() {
        return cadastrada;
    }

    public String exibirMapa() {
        StringBuilder mapa = new StringBuilder("===== MAPA DO CAMPO (umidade %) =====\n     ");
        for (int coluna = 0; coluna < COLUNAS; coluna++) {
            mapa.append(String.format("%8d", coluna + 1));
        }
        mapa.append('\n');
        for (int linha = 0; linha < LINHAS; linha++) {
            mapa.append(String.format("  %c  ", (char) ('A' + linha)));
            for (int coluna = 0; coluna < COLUNAS; coluna++) {
                double valor = umidade[linha][coluna];
                String marca = valor < LIMITE_IRRIGACAO ? "*" : " ";
                mapa.append(String.format(Locale.US, "%7.1f%s", valor, marca));
            }
            mapa.append('\n');
        }
        mapa.append("  * abaixo de 30%: precisa de irrigação\n");
        return mapa.toString();
    }

    public List<String> talhoesAbaixoDoLimite() {
        List<String> talhoes = new ArrayList<>();
        for (int linha = 0; linha < LINHAS; linha++) {
            for (int coluna = 0; coluna < COLUNAS; coluna++) {
                if (umidade[linha][coluna] < LIMITE_IRRIGACAO) {
                    talhoes.add(nomeTalhao(linha, coluna) + " (" + Formatador.numero(umidade[linha][coluna]) + "%)");
                }
            }
        }
        return talhoes;
    }

    public String gerarRelatorioIrrigacao() {
        StringBuilder relatorio = new StringBuilder("===== ALERTAS =====\n");
        int alertas = 0;
        for (int linha = 0; linha < LINHAS; linha++) {
            for (int coluna = 0; coluna < COLUNAS; coluna++) {
                String status = classificarTalhao(umidade[linha][coluna]);
                if (!status.equals(ADEQUADO)) {
                    relatorio.append(nomeTalhao(linha, coluna)).append(" - ").append(status)
                            .append(" (").append(Formatador.numero(umidade[linha][coluna])).append("%)\n");
                    alertas++;
                }
            }
        }
        if (alertas == 0) {
            relatorio.append("Nenhum talhão precisa de irrigação.\n");
        }
        relatorio.append("Total de alertas: ").append(alertas).append('\n');
        return relatorio.toString();
    }

    public String gerarRelatorioGerencial(String data) {
        double soma = 0;
        int criticos = 0;
        int atencao = 0;
        int adequados = 0;
        int linhaSeco = 0;
        int colunaSeco = 0;
        int linhaUmido = 0;
        int colunaUmido = 0;

        for (int linha = 0; linha < LINHAS; linha++) {
            for (int coluna = 0; coluna < COLUNAS; coluna++) {
                double valor = umidade[linha][coluna];
                soma += valor;
                String status = classificarTalhao(valor);
                if (status.equals(CRITICO)) {
                    criticos++;
                } else if (status.equals(ATENCAO)) {
                    atencao++;
                } else {
                    adequados++;
                }
                if (valor < umidade[linhaSeco][colunaSeco]) {
                    linhaSeco = linha;
                    colunaSeco = coluna;
                }
                if (valor > umidade[linhaUmido][colunaUmido]) {
                    linhaUmido = linha;
                    colunaUmido = coluna;
                }
            }
        }

        int totalTalhoes = LINHAS * COLUNAS;
        double media = soma / totalTalhoes;
        double necessidade = (criticos + atencao) * 100.0 / totalTalhoes;

        StringBuilder relatorio = new StringBuilder("===== RELATORIO DA FAZENDA =====\n");
        if (data != null) {
            relatorio.append("Data: ").append(data).append('\n');
        }
        relatorio.append("Media Geral: ").append(Formatador.numero(media)).append("%\n");
        relatorio.append("Talhoes Criticos: ").append(criticos).append('\n');
        relatorio.append("Talhoes em Atencao: ").append(atencao).append('\n');
        relatorio.append("Talhoes Adequados: ").append(adequados).append('\n');
        relatorio.append("Necessidade de Irrigacao:\n").append(Formatador.numero(necessidade)).append("%\n");
        relatorio.append("Talhao mais seco:\n").append(nomeTalhao(linhaSeco, colunaSeco)).append(" - ")
                .append(Formatador.numero(umidade[linhaSeco][colunaSeco])).append("%\n");
        relatorio.append("Talhao mais umido:\n").append(nomeTalhao(linhaUmido, colunaUmido)).append(" - ")
                .append(Formatador.numero(umidade[linhaUmido][colunaUmido])).append("%\n");
        return relatorio.toString();
    }

    public void salvarMapaTalhoes(Path arquivo) throws IOException {
        criarPasta(arquivo);
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            escritor.write(CABECALHO_CSV);
            escritor.newLine();
            for (int linha = 0; linha < LINHAS; linha++) {
                for (int coluna = 0; coluna < COLUNAS; coluna++) {
                    double valor = umidade[linha][coluna];
                    escritor.write(nomeTalhao(linha, coluna) + "," + Formatador.numero(valor) + "," + classificarTalhao(valor));
                    escritor.newLine();
                }
            }
        }
    }

    public boolean carregarMapaTalhoes(Path arquivo) throws IOException {
        if (Files.notExists(arquivo)) {
            return false;
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            leitor.readLine();
            String linhaArquivo;
            while ((linhaArquivo = leitor.readLine()) != null) {
                if (linhaArquivo.isBlank()) {
                    continue;
                }
                String[] campos = linhaArquivo.split(",");
                String talhao = campos[0].trim();
                int linha = talhao.charAt(0) - 'A';
                int coluna = Integer.parseInt(talhao.substring(1)) - 1;
                definirUmidade(linha, coluna, Double.parseDouble(campos[1].trim()));
            }
        }
        cadastrada = true;
        return true;
    }

    public void exportarRelatorio(Path arquivo, String data) throws IOException {
        criarPasta(arquivo);
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            escritor.write(gerarRelatorioGerencial(data));
        }
    }

    private static void criarPasta(Path arquivo) throws IOException {
        Path pasta = arquivo.toAbsolutePath().getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }
    }
}
