# AgroJava — Sistema Integrado do Agronegócio

Atividade da unidade curricular **Lógica de Programação e Algoritmos** (SENAI-SP).

O AgroJava simula o controle de produção agrícola e o monitoramento dos talhões de uma propriedade rural. Ele usa arrays, matrizes e arquivos CSV/TXT, e a entrada de dados é feita pelo terminal com `Scanner`.

## Como executar

### IntelliJ IDEA
1. `File > Open...` e selecione a pasta do projeto, ou `Get from VCS` com o link deste repositório.
2. No canto superior direito, escolha a configuração:
   - **AgroJava**: abre o menu principal.
   - **Testes AgroJava**: verifica os requisitos e mostra `[OK]` / `[FALHOU]`.

### Terminal (PowerShell)
```powershell
javac -encoding UTF-8 -d out (Get-ChildItem src,test -Recurse -Filter *.java).FullName
java -Dstdout.encoding=UTF-8 -cp out agrojava.Main
java -Dstdout.encoding=UTF-8 -cp out agrojava.TestesAgroJava
```

Requer Java 11 ou superior.

## Menu principal

```
========== AGROJAVA ==========
1) Cadastrar Dados
2) Exibir Mapa do Campo
3) Relatório de Alertas de Irrigação
4) Consultar Histórico de Chuvas
5) Semana Mais Chuvosa
6) Dashboard Climático
7) Relatório Gerencial da Fazenda
8) Exportar Relatório da Fazenda
0) Sair
```

A opção **1** abre um submenu para cadastrar as chuvas da semana ou a umidade dos talhões. A opção "Sair" passou para o **0** porque as evoluções acrescentaram novas opções ao menu.

## Requisitos atendidos

| Requisito | Onde está | Como funciona |
|---|---|---|
| RF01 Registro de Chuvas | `Main.cadastrarChuvas()`, `SemanaAgricola` | Array `double[7]` com a chuva de cada dia, média semanal e dia com maior chuva |
| RF02 Mapeamento de Umidade | `Main.cadastrarTalhoes()`, `Fazenda` | Matriz `double[4][4]`, mapa formatado e alerta dos talhões abaixo de 30% |
| RF03 Menu Interativo | `Main.menuPrincipal()` | Laço `do-while` com `switch` |
| RF04 Registrar Semana Agrícola | `HistoricoChuvas.salvarHistoricoChuvas()` | Acrescenta a semana ao CSV com `BufferedWriter`, sem sobrescrever |
| RF05 Consultar Histórico | `HistoricoChuvas.consultarHistoricoChuvas()` | Lê o CSV com `BufferedReader`, ignora o cabeçalho e funciona após reiniciar |
| RF06 Semana Mais Chuvosa | `HistoricoChuvas.semanaMaisChuvosa()` | Busca do maior total entre todos os registros |
| RF07 Dashboard Climático | `HistoricoChuvas.gerarDashboardClimatico()` | Quantidade de semanas, volume acumulado, semana mais chuvosa, semana mais seca e média geral |
| RF08 Salvar Mapa de Umidade | `Fazenda.salvarMapaTalhoes()` | Exporta os 16 talhões e cria a pasta e o arquivo automaticamente |
| RF09 Classificar Talhões | `Fazenda.classificarTalhao()` | < 20 Crítico, 20 a 30 Atenção, > 30 Adequado |
| RF10 Relatório de Irrigação | `Fazenda.gerarRelatorioIrrigacao()` | Lista só os talhões Crítico/Atenção e o total de alertas |
| RF11 Relatório Gerencial | `Fazenda.gerarRelatorioGerencial()` | Média, críticos, adequados, % de irrigação, talhão mais seco e mais úmido |
| RF12 Exportação dos Relatórios | `Fazenda.exportarRelatorio()` | Grava `relatorio_fazenda.txt` com a data do dia |

## Arquivos gerados

Os arquivos ficam na pasta `dados/`, criada automaticamente:

| Arquivo | Conteúdo |
|---|---|
| `historico_chuvas.csv` | `data,seg,ter,qua,qui,sex,sab,dom,media,total` |
| `mapa_umidade.csv` | `talhao,umidade,status` |
| `relatorio_fazenda.txt` | Relatório gerencial exportado |

Ao abrir, o programa carrega o último mapa de umidade salvo, então os relatórios continuam disponíveis depois de reiniciar.

## Decisões adotadas

- **Necessidade de irrigação (RF11):** é o percentual de talhões em Crítico **ou** Atenção, porque são os talhões que o RF10 considera que precisam de ação.
- **Umidade de exatamente 30%:** é classificada como Atenção, conforme a faixa "20 - 30" do RF09.
- **Entradas inválidas:** datas, números fora da faixa e textos são recusados, e o programa pede o valor de novo.

## Estrutura

```
agrojava/
├── src/agrojava/
│   ├── Main.java              menu e entrada de dados
│   ├── SemanaAgricola.java    array de chuvas da semana
│   ├── HistoricoChuvas.java   persistência e análise das semanas
│   ├── Fazenda.java           matriz de umidade, classificação e relatórios
│   └── Formatador.java        formatação de números
└── test/agrojava/
    └── TestesAgroJava.java    testes dos requisitos
```
