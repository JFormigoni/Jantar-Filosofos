/**
 * Classe MesaDeadlock — DEMONSTRAÇÃO DE DEADLOCK
 *
 * Execute esta classe para OBSERVAR o deadlock acontecendo.
 * O programa tende a travar em poucos segundos, com todos os
 * filósofos segurando um garfo e esperando o próximo.
 *
 * Compare com Mesa.java, onde o mesmo problema é resolvido.
 */
public class MesaDeadlock {

    private static final int NUM_FILOSOFOS = 5;

    public static void main(String[] args) throws InterruptedException {

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║   JANTAR DOS FILÓSOFOS — Demonstração de DEADLOCK        ║");
        System.out.println("║   ATENÇÃO: Este programa tende a travar!                  ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
        System.out.println();

        Garfo[] garfos = new Garfo[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            garfos[i] = new Garfo(i);
        }

        FilosofoDeadlock[] filosofos = new FilosofoDeadlock[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            filosofos[i] = new FilosofoDeadlock(
                    i,
                    garfos[i],
                    garfos[(i + 1) % NUM_FILOSOFOS]
            );
        }

        System.out.println("▶ Iniciando versão ingênua (todos pegam esquerdo→direito)...");
        System.out.println("──────────────────────────────────────────────────────────");

        for (FilosofoDeadlock f : filosofos) {
            f.start();
        }

        // Deixa rodar por 10 segundos (provavelmente travará antes)
        Thread.sleep(10_000);

        System.out.println();
        System.out.println("⚠ Tempo esgotado. Encerrando demonstração de deadlock.");
        for (FilosofoDeadlock f : filosofos) {
            f.interrupt();
        }
    }
}
