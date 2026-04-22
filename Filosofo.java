import java.util.Random;

public class Filosofo extends Thread {

    public enum Estado { PENSANDO, COM_FOME, COMENDO }

    private final int id;
    private final Garfo garfoEsquerdo;
    private final Garfo garfoDireito;
    private final boolean ordemInversa;
    private final Random random;

    private Estado estadoAtual = Estado.PENSANDO;
    private int refeicoes = 0;

    private static final int TEMPO_MIN_PENSAR = 500;
    private static final int TEMPO_MAX_PENSAR = 2000;
    private static final int TEMPO_MIN_COMER = 500;
    private static final int TEMPO_MAX_COMER = 1500;
    private static final int ESPERA_RETRY = 100;
    public Filosofo(int id, Garfo garfoEsquerdo, Garfo garfoDireito, boolean ordemInversa) {
        this.id = id;
        this.garfoEsquerdo = garfoEsquerdo;
        this.garfoDireito = garfoDireito;
        this.ordemInversa = ordemInversa;
        this.random = new Random();
        this.setName("Filósofo-" + id);
    }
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

    private void pensar() throws InterruptedException {
        mudarEstado(Estado.PENSANDO);
        log("está PENSANDO...");
        Thread.sleep(TEMPO_MIN_PENSAR + random.nextInt(TEMPO_MAX_PENSAR - TEMPO_MIN_PENSAR));
    }

    private void ficarComFome() throws InterruptedException {
        mudarEstado(Estado.COM_FOME);
        log("está COM FOME e tentando pegar os garfos...");
        adquirirGarfos();
    }

    private void comer() throws InterruptedException {
        mudarEstado(Estado.COMENDO);
        refeicoes++;
        log("está COMENDO (refeição nº " + refeicoes + ") 🍝");
        Thread.sleep(TEMPO_MIN_COMER + random.nextInt(TEMPO_MAX_COMER - TEMPO_MIN_COMER));
        soltarGarfos();
        log("terminou de comer e largou os garfos.");
    }

    private void adquirirGarfos() throws InterruptedException {
        Garfo primeiro = ordemInversa ? garfoDireito : garfoEsquerdo;
        Garfo segundo = ordemInversa ? garfoEsquerdo : garfoDireito;

        while (true) {
            if (primeiro.tentarPegar()) {
                if (segundo.tentarPegar()) {
                    return;
                } else {
                    primeiro.soltar();
                    log("não conseguiu o 2º garfo, liberando e aguardando...");
                }
            }
            Thread.sleep(ESPERA_RETRY + random.nextInt(ESPERA_RETRY));
        }
    }

    private void soltarGarfos() {
        garfoEsquerdo.soltar();
        garfoDireito.soltar();
    }

    private synchronized void mudarEstado(Estado novoEstado) {
        this.estadoAtual = novoEstado;
    }

    private void log(String mensagem) {
        System.out.printf("[%s] Filósofo %d %s%n", Thread.currentThread().getName(), id, mensagem);
    }

    public Estado getEstadoAtual() { return estadoAtual; }
    public int getRefeicoes() { return refeicoes; }
    public int getFilosofoId() { return id; }
}
