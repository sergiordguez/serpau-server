package app.serpau.compartido;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

public final class DespuesDeConfirmar {

    private DespuesDeConfirmar() {
    }

    /** Ejecuta la acción cuando la transacción actual se confirma, o en el acto si no hay transacción. */
    public static void ejecutar(Runnable accion) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            accion.run();
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                accion.run();
            }
        });
    }
}
