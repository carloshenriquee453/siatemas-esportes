package excecoes;

// excecao "pai" de todas as regras de negocio do sistema
public class RegraNegocioException extends Exception {
    public RegraNegocioException(String msg) {
        super(msg);
    }
}
