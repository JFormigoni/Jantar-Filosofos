import java.util.Random;

/**
 * Classe Filosofo
 * Representa um filósofo como uma Thread independente.
 *
 * SOLUÇÃO IMPLEMENTADA: Hierarquia de Recursos
 * O filósofo de índice mais alto (filósofo 4) pega os garfos em ordem inversa.
 * Isso quebra a circularidade necessária para um deadlock.
 *
 * EXPLICAÇÃO DO DEADLOCK (solução ingênua):
 * Se todos pegassem o garfo esquerdo primeiro e depois o direito,
 * poderia ocorrer: F0 segura G0, F1 segura G1, F2 segura G2,
 * F3 segura G3, F4 segura G4. Todos esperam o próximo garfo → DEADLOCK.
 *
 * COMO A HIERARQUIA RESOLVE:
 * F4 tenta pegar G0 (direita) ANTES de G4 (esquerda).
 * Assim, F4 e F0 competem por G0, mas nunca formam o ciclo fechado.
 */
public class Filosofo extends Thread {

    // ── Estados possíveis ────────────────────────────────────────────────────
    public enum Estado {
        PENSANDO, COM_FOME, COMENDO
    }

    // ── Atributos ────────────────────────────────────────────────────────────
    private final int id;
    private final Garfo garfoEsquerdo;
    private final Garfo garfoDireito;
    private final boolean ordemInversa;   // true apenas para o último filósofo
    private final Random random;

    private Estado estadoAtual = Estado.PENSANDO;
    private int refeicoes = 0;

    // Parâmetros de tempo (milissegundos)
    private static final int TEMPO_MIN_PENSAR  = 500;
    private static final int TEMPO_MAX_PENSAR  = 2000;
    private static final int TEMPO_MIN_COMER   = 500;
    private static final int TEMPO_MAX_COMER   = 1500;
    private static final int ESPERA_RETRY      = 100;  // pausa antes de nova tentativa

    // ── Construtor ───────────────────────────────────────────────────────────
    public Filosofo(int id, Garfo garfoEsquerdo, Garfo garfoDireito, boolean ordemInversa) {
        this.id            = id;
        this.garfoEsquerdo = garfoEsquerdo;
        this.garfoDireito  = garfoDireito;
        this.ordemInversa  = ordemInversa;
        this.random        = new Random();
        this.setName("Filósofo-" + id);
    }

    // ── Ciclo de vida ────────────────────────────────────────────────────────
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                pensar();
                ficarComFome();
                comer();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log("encerrou sua refeição. Total de refeições: " + refeicoes);
        }
    }

    // ── Ações ────────────────────────────────────────────────────────────────

    /** Filósofo fica pensando por um tempo aleatório. */
    private void pensar() throws InterruptedException {
        mudarEstado(Estado.PENSANDO);
        log("está PENSANDO...");
        int tempo = TEMPO_MIN_PENSAR + random.nextInt(TEMPO_MAX_PENSAR - TEMPO_MIN_PENSAR);
        Thread.sleep(tempo);
    }

    /** Filósofo fica com fome e tenta adquirir os dois garfos. */
    private void ficarComFome() throws InterruptedException {
        mudarEstado(Estado.COM_FOME);
        log("está COM FOME e tentando pegar os garfos...");
        adquirirGarfos();
    }

    /** Filósofo come por um tempo aleatório e depois solta os garfos. */
    private void comer() throws InterruptedException {
        mudarEstado(Estado.COMENDO);
        refeicoes++;
        log("está COMENDO (refeição nº " + refeicoes + ") 🍝");
        int tempo = TEMPO_MIN_COMER + random.nextInt(TEMPO_MAX_COMER - TEMPO_MIN_COMER);
        Thread.sleep(tempo);
        soltarGarfos();
        log("terminou de comer e largou os garfos.");
    }

    // ── Aquisição de garfos (com tryLock para evitar bloqueio indefinido) ───

    /**
     * Tenta adquirir os dois garfos.
     *
     * Usa tryLock(): se não conseguir ambos ao mesmo tempo, solta o que
     * já pegou e espera antes de tentar novamente, evitando deadlock por
     * "espera circular" e também livelock por backoff com jitter aleatório.
     *
     * Ordem dos garfos:
     *   - Filósofos normais   → esquerdo primeiro, depois direito
     *   - Filósofo de índice maior (ordemInversa=true) → direito primeiro, depois esquerdo
     *     Isso implementa a estratégia de HIERARQUIA DE RECURSOS.
     */
    private void adquirirGarfos() throws InterruptedException {
        Garfo primeiro  = ordemInversa ? garfoDireito  : garfoEsquerdo;
        Garfo segundo   = ordemInversa ? garfoEsquerdo : garfoDireito;

        while (true) {
            if (primeiro.tentarPegar()) {
                if (segundo.tentarPegar()) {
                    // Conseguiu ambos — pode comer!
                    return;
                } else {
                    // Não conseguiu o segundo; libera o primeiro para evitar deadlock
                    primeiro.soltar();
                    log("não conseguiu o 2º garfo, liberando e aguardando...");
                }
            }
            // Backoff com jitter para reduzir contenção (evita livelock)
            int espera = ESPERA_RETRY + random.nextInt(ESPERA_RETRY);
            Thread.sleep(espera);
        }
    }

    /** Solta os dois garfos após comer. */
    private void soltarGarfos() {
        garfoEsquerdo.soltar();
        garfoDireito.soltar();
    }

    // ── Utilitários ──────────────────────────────────────────────────────────

    private synchronized void mudarEstado(Estado novoEstado) {
        this.estadoAtual = novoEstado;
    }

    private void log(String mensagem) {
        System.out.printf("[%s] Filósofo %d %s%n",
                Thread.currentThread().getName(),
                id,
                mensagem);
    }

    public Estado getEstadoAtual() { return estadoAtual; }
    public int getRefeicoes()      { return refeicoes;   }
    public int getFilosofoId()     { return id;          }
}
