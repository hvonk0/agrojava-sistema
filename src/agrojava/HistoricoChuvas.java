package agrojava;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class HistoricoChuvas {
    private final Path arquivo;

    public HistoricoChuvas(Path arquivo) {
        this.arquivo = arquivo;
    }

    public void salvarHistoricoChuvas(SemanaAgricola semana) throws IOException {
        Path pasta = arquivo.toAbsolutePath().getParent();
        if (pasta != null) {
            Files.createDirectories(pasta);
        }
        boolean arquivoNovo = Files.notExists(arquivo) || Files.size(arquivo) == 0;
        try (BufferedWriter escritor = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (arquivoNovo) {
                escritor.write(SemanaAgricola.CABECALHO_CSV);
                escritor.newLine();
            }
            escritor.write(semana.paraCsv());
            escritor.newLine();
        }
    }

    public List<SemanaAgricola> consultarHistoricoChuvas() throws IOException {
        List<SemanaAgricola> semanas = new ArrayList<>();
        if (Files.notExists(arquivo)) {
            return semanas;
        }
        try (BufferedReader leitor = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
            leitor.readLine();
            String linha;
            while ((linha = leitor.readLine()) != null) {
                if (!linha.isBlank()) {
                    semanas.add(SemanaAgricola.deCsv(linha));
                }
            }
        }
        return semanas;
    }

    public static SemanaAgricola semanaMaisChuvosa(List<SemanaAgricola> semanas) {
        if (semanas.isEmpty()) {
            return null;
        }
        SemanaAgricola maior = semanas.get(0);
        for (SemanaAgricola semana : semanas) {
            if (semana.calcularTotal() > maior.calcularTotal()) {
                maior = semana;
            }
        }
        return maior;
    }

    public static SemanaAgricola semanaMaisSeca(List<SemanaAgricola> semanas) {
        if (semanas.isEmpty()) {
            return null;
        }
        SemanaAgricola menor = semanas.get(0);
        for (SemanaAgricola semana : semanas) {
            if (semana.calcularTotal() < menor.calcularTotal()) {
                menor = semana;
            }
        }
        return menor;
    }

    public static double volumeAcumulado(List<SemanaAgricola> semanas) {
        double volume = 0;
        for (SemanaAgricola semana : semanas) {
            volume += semana.calcularTotal();
        }
        return volume;
    }

    public static double mediaGeral(List<SemanaAgricola> semanas) {
        if (semanas.isEmpty()) {
            return 0;
        }
        return volumeAcumulado(semanas) / semanas.size();
    }

    public static String gerarDashboardClimatico(List<SemanaAgricola> semanas) {
        StringBuilder painel = new StringBuilder("===== DASHBOARD =====\n");
        if (semanas.isEmpty()) {
            return painel.append("Nenhuma semana cadastrada.\n").toString();
        }
        SemanaAgricola chuvosa = semanaMaisChuvosa(semanas);
        SemanaAgricola seca = semanaMaisSeca(semanas);
        painel.append("Semanas cadastradas: ").append(semanas.size()).append('\n');
        painel.append("Volume acumulado: ").append(Formatador.numero(volumeAcumulado(semanas))).append(" mm\n");
        painel.append("Maior chuva:\n").append(Formatador.numero(chuvosa.calcularTotal()))
                .append(" mm (semana ").append(chuvosa.getData()).append(")\n");
        painel.append("Menor chuva:\n").append(Formatador.numero(seca.calcularTotal()))
                .append(" mm (semana ").append(seca.getData()).append(")\n");
        painel.append("Média geral:\n").append(Formatador.decimal(mediaGeral(semanas))).append(" mm\n");
        return painel.toString();
    }
}
