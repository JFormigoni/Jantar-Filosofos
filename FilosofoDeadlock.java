import java.util.Random;

/**
 * Classe FilosofoDeadlock — VERSÃO INGÊNUA (demonstração de deadlock)
 *
 * ATENÇÃO: Esta implementação é PROPOSITALMENTE FALHA.
 * Serve apenas para ilustrar como o deadlock ocorre.
 *
 * COMO O DEADLOCK ACONTECE:
 * ─────────────────────────
 * Todos os filósofos seguem a mesma estratégia:
 *   1. Pegar o garfo à ESQUERDA (bloqueante)
 *   2. Pegar o garfo à DIREITA  (bloqueante)
 *
 * Cenário de deadlock:
 *   F0 segura G0, espera G1
 *   F1 segura G1, espera G2
 *   F2 segura G2, espera G3
 *   F3 segura G3, espera G4
 *   F4 segura G4, espera G0  ← ciclo fechado → DEADLOCK
 *
 * Neste estado, nenhuma thread consegue progredir.
 *
 * NÃO USE EM PRODUÇÃO — use a classe Filosofo.java com a solução correta.
 */
public class FilosofoDeadlock extends Thread {

    public enum Estado { PENSANDO, COM_FOME, COMENDO }

    private final int id;
    private final Garfo garfoEsquerdo;
    private final Garfo garfoDireito;
    private final Random random;

    private Estado estadoAtual = Estado.PENSANDO;

    public FilosofoDeadlock(int id, Garfo esquerdo, Garfo direito) {
        this.id            = id;
        this.garfoEsquerdo = esquerdo;
        this.garfoDireito  = direito;
        this.random        = new Random();
        this.setName("FilósofoDeadlock-" + id);
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                pensar();
                // PONTO CRÍTICO: pega esquerdo depois direito — TODOS fazem isso
                log("está COM FOME → tentando pegar garfo ESQUERDO (" + garfoEsquerdo.getId() + ")");
                garfoEsquerdo.pegar(); // bloqueante — pode travar aqui para sempre
                log("pegou garfo " + garfoEsquerdo.getId() + " → tentando pegar garfo DIREITO (" + garfoDireito.getId() + ")");
                garfoDireito.pegar();  // bloqueante — em deadlock, nunca chega aqui
                comer();
                garfoEsquerdo.soltar();
                garfoDireito.soltar();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void pensar() throws InterruptedException {
        estadoAtual = Estado.PENSANDO;
        log("está PENSANDO...");
        Thread.sleep(300 + random.nextInt(700));
    }

    private void comer() throws InterruptedException {
        estadoAtual = Estado.COMENDO;
        log("está COMENDO 🍝");
        Thread.sleep(300 + random.nextInt(700));
    }

    private void log(String msg) {
        System.out.printf("[%s] Filósofo %d %s%n", Thread.currentThread().getName(), id, msg);
    }
}
