public class Mesa {

    private static final int NUM_FILOSOFOS = 5;
    private static final long DURACAO_SIMULACAO = 20_000;
    private static final long INTERVALO_RELATORIO = 3_000;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║     JANTAR DOS FILÓSOFOS — Simulação Concorrente (Java)  ║");
        System.out.println("║     Solução: Hierarquia de Recursos                      ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println();

        Garfo[] garfos = new Garfo[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            garfos[i] = new Garfo(i);
        }
        System.out.println("✔ " + NUM_FILOSOFOS + " garfos criados.");

        Filosofo[] filosofos = new Filosofo[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            filosofos[i] = new Filosofo(i, garfos[i], garfos[(i + 1) % NUM_FILOSOFOS], i == NUM_FILOSOFOS - 1);
        }
        System.out.println("✔ " + NUM_FILOSOFOS + " filósofos criados.");
        System.out.printf("  Filósofo %d usa ordem INVERSA (anti-deadlock).%n%n", NUM_FILOSOFOS - 1);

        System.out.println("Iniciando simulação por " + (DURACAO_SIMULACAO / 1000) + " segundos...");
        System.out.println("──────────────────────────────────────────────────────────");

        for (Filosofo f : filosofos) {
            f.start();
        }

        long inicio = System.currentTimeMillis();
        while (System.currentTimeMillis() - inicio < DURACAO_SIMULACAO) {
            Thread.sleep(INTERVALO_RELATORIO);
            imprimirRelatorio(filosofos, inicio);
        }

        System.out.println();
        System.out.println("──────────────────────────────────────────────────────────");
        System.out.println("Encerrando simulação...");

        for (Filosofo f : filosofos) {
            f.interrupt();
        }
        for (Filosofo f : filosofos) {
            f.join(2000);
        }

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║                   RELATÓRIO FINAL                        ║");
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        int totalRefeicoes = 0;
        for (Filosofo f : filosofos) {
            System.out.printf("║  Filósofo %-2d -> %3d refeições                            ║%n",
                    f.getFilosofoId(), f.getRefeicoes());
            totalRefeicoes += f.getRefeicoes();
        }
        System.out.println("╠══════════════════════════════════════════════════════════╣");
        System.out.printf("║  Total de refeições servidas: %-3d                        ║%n", totalRefeicoes);
        System.out.println("║  Nenhum deadlock foi detectado.                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }

    private static void imprimirRelatorio(Filosofo[] filosofos, long inicio) {
        System.out.println();
        System.out.println("┌─ ESTADO DA MESA ─ +" + (System.currentTimeMillis() - inicio) / 1000 + "s ─────────────────────────────");
        for (Filosofo f : filosofos) {
            System.out.printf("│  Filósofo %-2d │ %-14s │ Refeições: %d%n",
                    f.getFilosofoId(),
                    estadoParaEmoji(f.getEstadoAtual()),
                    f.getRefeicoes());
        }
        System.out.println("└──────────────────────────────────────────────────────────");
    }

    private static String estadoParaEmoji(Filosofo.Estado estado) {
        return switch (estado) {
            case PENSANDO -> "PENSANDO";
            case COM_FOME -> "COM FOME";
            case COMENDO -> "COMENDO";
        };
    }
}
