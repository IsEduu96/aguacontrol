package cl.duoc.aguapurificada.model;

/**
 * Contrato común: indica si el envase de un pedido vuelve a la purificadora
 * para ser lavado y reutilizado.
 */
public interface Retornable {

    boolean esRetornable();

    /** Recargo por envase cuando NO es retornable (envase nuevo desechable). */
    int RECARGO_ENVASE = 1000;
}
