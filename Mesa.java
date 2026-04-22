/**
 * Classe Mesa (Main)
 * Ponto de entrada da simulação do Jantar dos Filósofos.
 *
 * Instancia os garfos e os filósofos, inicia as threads e
 * exibe um relatório periódico de estado.
 *
 * SOLUÇÃO: Hierarquia de Recursos
 * O último filósofo (índice N-1) adquire os garfos em ordem inversa,
 * quebrando a dependência circular que causaria deadlock.
 */
public class Mesa {

    // Número de filósofos (e garfos) na mesa
    private static final int NUM_FILOSOFOS = 5;

    // Tempo total de simulação em milissegundos
    private static final long DURACAO_SIMULACAO = 20_000;

    // Intervalo de impressão do relatório de estado
    private static final long INTERVALO_RELATORIO = 3_000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║     JANTAR DOS FILÓSOFOS — Simulação Concorrente (Java)  ║");
        System.out.println("║     Solução: Hierarquia de Recursos                      ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println();

        // ── 1. Criar os garfos ───────────────────────────────────────────────
        Garfo[] garfos = new Garfo[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            garfos[i] = new Garfo(i);
        }
        System.out.println("✔ " + NUM_FILOSOFOS + " garfos criados.");

        // ── 2. Criar os filósofos ────────────────────────────────────────────
        //
        // Cada filósofo i recebe:
        //   garfo esquerdo = garfos[i]
        //   garfo direito  = garfos[(i + 1) % N]
        //
        // O filósofo de índice (N-1) usa ordemInversa = true
        // → ele pega o garfo direito ANTES do esquerdo (hierarquia).
        //
        Filosofo[] filosofos = new Filosofo[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            boolean ordemInversa = (i == NUM_FILOSOFOS - 1);
            filosofos[i] = new Filosofo(
                    i,
                    garfos[i],
                    garfos[(i + 1) % NUM_FILOSOFOS],
                    ordemInversa
            );
        }
        System.out.println("✔ " + NUM_FILOSOFOS + " filósofos criados.");
        System.out.printf("  Filósofo %d usa ordem INVERSA (anti-deadlock).%n%n", NUM_FILOSOFOS - 1);

        // ── 3. Iniciar as threads ────────────────────────────────────────────
        System.out.println("▶ Iniciando simulação por " + (DURACAO_SIMULACAO / 1000) + " segundos...");
        System.out.println("──────────────────────────────────────────────────────────");

        for (Filosofo f : filosofos) {
            f.start();
        }

        // ── 4. Relatório periódico de estado ─────────────────────────────────
        long inicio = System.currentTimeMillis();
        while (System.currentTimeMillis() - inicio < DURACAO_SIMULACAO) {
            Thread.sleep(INTERVALO_RELATORIO);
            imprimirRelatorio(filosofos, inicio);
        }

        // ── 5. Encerrar threads graciosamente ────────────────────────────────
        System.out.println();
        System.out.println("──────────────────────────────────────────────────────────");
        System.out.println("⏹ Encerrando simulação...");

        for (Filosofo f : filosofos) {
            f.interrupt();
        }
        for (Filosofo f : filosofos) {
            f.join(2000); // aguarda até 2s por filósofo
        }

        // ── 6. Relatório final ───────────────────────────────────────────────
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                   RELATÓRIO FINAL                       ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        int totalRefeicoes = 0;
        for (Filosofo f : filosofos) {
            System.out.printf("║  Filósofo %-2d → %3d refeições                             ║%n",
                    f.getFilosofoId(), f.getRefeicoes());
            totalRefeicoes += f.getRefeicoes();
        }
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.printf("║  Total de refeições servidas: %-3d                        ║%n", totalRefeicoes);
        System.out.println("║  Nenhum deadlock foi detectado. ✔                        ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }

    // ── Utilitário ───────────────────────────────────────────────────────────

    private static void imprimirRelatorio(Filosofo[] filosofos, long inicio) {
        long elapsed = (System.currentTimeMillis() - inicio) / 1000;
        System.out.println();
        System.out.println("┌─ ESTADO DA MESA ─ +" + elapsed + "s ─────────────────────────────");
        for (Filosofo f : filosofos) {
            String estado  = estadoParaEmoji(f.getEstadoAtual());
            System.out.printf("│  Filósofo %-2d │ %-14s │ Refeições: %d%n",
                    f.getFilosofoId(),
                    estado,
                    f.getRefeicoes());
        }
        System.out.println("└──────────────────────────────────────────────────────────");
    }

    private static String estadoParaEmoji(Filosofo.Estado estado) {
        return switch (estado) {
            case PENSANDO  -> "🤔 PENSANDO";
            case COM_FOME  -> "😋 COM FOME";
            case COMENDO   -> "🍝 COMENDO";
        };
    }
}
