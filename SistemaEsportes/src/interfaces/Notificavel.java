package interfaces;

import java.util.List;

// quem pode receber avisos do sistema
public interface Notificavel {
    void receberNotificacao(String msg);
    List<String> getNotificacoes();
}
