import java.io.*;
import java.util.*;

public class Main {

    static class Time {
        String nome;
        int pontos = 0;
        int golsFeitos = 0;
        int golsSofridos = 0;
        int vitorias = 0;
        int empates = 0;
        int derrotas = 0;
        int jogos = 0;

        Time(String nome) {
            this.nome = nome;
        }

        int saldoGols() {
            return golsFeitos - golsSofridos;
        }
    }

    public static void main(String[] args) {
        Map<String, Time> tabela = new LinkedHashMap<>();

        // Tenta ler o arquivo jogos.txt na mesma pasta do .jar ou do projeto
        String[] caminhosTentativa = {
            "jogos.txt",
            "src/main/resources/jogos.txt",
            "Atividade_005_-_ANEXO_-_jogos.txt"
        };

        File arquivo = null;
        for (String caminho : caminhosTentativa) {
            File f = new File(caminho);
            if (f.exists()) {
                arquivo = f;
                break;
            }
        }

        if (arquivo == null) {
            System.out.println("Erro: arquivo jogos.txt nao encontrado.");
            System.out.println("Coloque o arquivo jogos.txt na mesma pasta do programa.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            int numeroLinha = 0;

            while ((linha = br.readLine()) != null) {
                numeroLinha++;
                linha = linha.trim();

                // Ignora linhas vazias
                if (linha.isEmpty()) continue;

                String[] partes = linha.split(",");

                // Precisa ter pelo menos 4 colunas
                if (partes.length < 4) continue;

                String nomeA = partes[1].trim().replace("_", " ");
                String nomeB = partes[2].trim().replace("_", " ");
                String resultado = partes[3].trim();

                // Ignora jogos adiados (ex: "V ,x   ADI   Vitória")
                if (resultado.contains("ADI") || resultado.equalsIgnoreCase("x") || resultado.isEmpty()) {
                    continue;
                }

                // Ignora se o resultado não tem o formato NxN
                if (!resultado.matches("\\d+x\\d+")) continue;

                String[] placar = resultado.split("x");
                int golsA = Integer.parseInt(placar[0].trim());
                int golsB = Integer.parseInt(placar[1].trim());

                // Garante que os times existam na tabela
                tabela.putIfAbsent(nomeA, new Time(nomeA));
                tabela.putIfAbsent(nomeB, new Time(nomeB));

                Time timeA = tabela.get(nomeA);
                Time timeB = tabela.get(nomeB);

                timeA.jogos++;
                timeB.jogos++;
                timeA.golsFeitos += golsA;
                timeA.golsSofridos += golsB;
                timeB.golsFeitos += golsB;
                timeB.golsSofridos += golsA;

                if (golsA > golsB) {
                    // Time A venceu
                    timeA.pontos += 3;
                    timeA.vitorias++;
                    timeB.derrotas++;
                } else if (golsB > golsA) {
                    // Time B venceu
                    timeB.pontos += 3;
                    timeB.vitorias++;
                    timeA.derrotas++;
                } else {
                    // Empate
                    timeA.pontos += 1;
                    timeB.pontos += 1;
                    timeA.empates++;
                    timeB.empates++;
                }
            }

        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo: " + e.getMessage());
            return;
        }

        // Ordena por pontos desc, depois saldo de gols desc, depois gols feitos desc
        List<Time> classificacao = new ArrayList<>(tabela.values());
        classificacao.sort((a, b) -> {
            if (b.pontos != a.pontos) return b.pontos - a.pontos;
            if (b.saldoGols() != a.saldoGols()) return b.saldoGols() - a.saldoGols();
            return b.golsFeitos - a.golsFeitos;
        });

        // Exibe a tabela
        System.out.println();
        System.out.println("=== TABELA DE CLASSIFICAÇÃO - BRASILEIRÃO ===");
        System.out.println();
        System.out.printf("%-4s %-25s %-3s %-3s %-3s %-3s %-3s %-4s %-4s %-6s%n",
            "#", "Time", "PG", "J", "V", "E", "D", "GP", "GC", "SG");
        System.out.println("-----------------------------------------------------------------");

        for (int i = 0; i < classificacao.size(); i++) {
            Time t = classificacao.get(i);
            System.out.printf("%-4s %-25s %-3d %-3d %-3d %-3d %-3d %-4d %-4d %-6d%n",
                (i + 1) + "º",
                t.nome,
                t.pontos,
                t.jogos,
                t.vitorias,
                t.empates,
                t.derrotas,
                t.golsFeitos,
                t.golsSofridos,
                t.saldoGols()
            );
        }

        System.out.println("-----------------------------------------------------------------");
        System.out.println("PG=Pontos  J=Jogos  V=Vitórias  E=Empates  D=Derrotas");
        System.out.println("GP=Gols Pró  GC=Gols Contra  SG=Saldo de Gols");
        System.out.println();
    }
}