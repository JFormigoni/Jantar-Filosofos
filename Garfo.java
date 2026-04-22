import java.util.concurrent.locks.ReentrantLock;

/**
 * Classe Garfo
 * Representa um recurso compartilhado entre dois filósofos adjacentes.
 * Utiliza ReentrantLock para garantir acesso exclusivo ao garfo.
 */
public class Garfo {

    private final int id;
    private final ReentrantLock lock;

    public Garfo(int id) {
        this.id = id;
        this.lock = new ReentrantLock();
    }

    /**
     * Tenta pegar o garfo de forma bloqueante.
     * A thread ficará suspensa até que o garfo esteja disponível.
     */
    public void pegar() {
        lock.lock();
    }

    /**
     * Tenta pegar o garfo de forma não-bloqueante (tryLock).
     * Retorna imediatamente true (conseguiu) ou false (não conseguiu).
     */
    public boolean tentarPegar() {
        return lock.tryLock();
    }

    /**
     * Libera o garfo para que outro filósofo possa utilizá-lo.
     */
    public void soltar() {
        lock.unlock();
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return "Garfo-" + id;
    }
}
