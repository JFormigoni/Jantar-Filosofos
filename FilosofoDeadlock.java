import java.util.Random;

public class FilosofoDeadlock extends Thread {

    public enum Estado { PENSANDO, COM_FOME, COMENDO }

    private final int id;
    private final Garfo garfoEsquerdo;
    private final Garfo garfoDireito;
    private final Random random;

    public FilosofoDeadlock(int id, Garfo esquerdo, Garfo direito) {
        this.id = id;
        this.garfoEsquerdo = esquerdo;
        this.garfoDireito = direito;
        this.random = new Random();
        this.setName("FilósofoDeadlock-" + id);
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                pensar();
                log("está COM FOME -> tentando pegar garfo ESQUERDO (" + garfoEsquerdo.getId() + ")");
                garfoEsquerdo.pegar();
                log("pegou garfo " + garfoEsquerdo.getId() + " -> tentando pegar garfo DIREITO (" + garfoDireito.getId() + ")");
                garfoDireito.pegar();
                comer();
                garfoEsquerdo.soltar();
                garfoDireito.soltar();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void pensar() throws InterruptedException {
        log("está PENSANDO...");
        Thread.sleep(300 + random.nextInt(700));
    }

    private void comer() throws InterruptedException {
        log("está COMENDO");
        Thread.sleep(300 + random.nextInt(700));
    }

    private void log(String msg) {
        System.out.printf("[%s] Filósofo %d %s%n", Thread.currentThread().getName(), id, msg);
    }
}
