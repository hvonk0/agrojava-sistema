package agrojava;

public class SemanaAgricola {
    public static final String[] DIAS = {
            "Segunda-feira", "Terça-feira", "Quarta-feira", "Quinta-feira",
            "Sexta-feira", "Sábado", "Domingo"
    };
    public static final String CABECALHO_CSV = "data,seg,ter,qua,qui,sex,sab,dom,media,total";

    private final String data;
    private final double[] chuvas;

    public SemanaAgricola(String data, double[] chuvas) {
        if (chuvas.length != DIAS.length) {
            throw new IllegalArgumentException("A semana precisa ter 7 dias de chuva.");
        }
        this.data = data;
        this.chuvas = chuvas.clone();
    }

    public String getData() {
        return data;
    }

    public double[] getChuvas() {
        return chuvas.clone();
    }

    public double calcularTotal() {
        double total = 0;
        for (double chuva : chuvas) {
            total += chuva;
        }
        return total;
    }

    public double calcularMedia() {
        return calcularTotal() / chuvas.length;
    }

    public int indiceDiaMaisChuvoso() {
        int maior = 0;
        for (int dia = 1; dia < chuvas.length; dia++) {
            if (chuvas[dia] > chuvas[maior]) {
                maior = dia;
            }
        }
        return maior;
    }

    public String paraCsv() {
        StringBuilder linha = new StringBuilder(data);
        for (double chuva : chuvas) {
            linha.append(',').append(Formatador.numero(chuva));
        }
        linha.append(',').append(Formatador.decimal(calcularMedia()));
        linha.append(',').append(Formatador.numero(calcularTotal()));
        return linha.toString();
    }

    public static SemanaAgricola deCsv(String linha) {
        String[] campos = linha.split(",");
        if (campos.length < DIAS.length + 1) {
            throw new IllegalArgumentException("Linha inválida no histórico: " + linha);
        }
        double[] chuvas = new double[DIAS.length];
        for (int dia = 0; dia < DIAS.length; dia++) {
            chuvas[dia] = Double.parseDouble(campos[dia + 1].trim());
        }
        return new SemanaAgricola(campos[0].trim(), chuvas);
    }
}
