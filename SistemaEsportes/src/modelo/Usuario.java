package modelo;

import interfaces.Notificavel;
import java.util.ArrayList;
import java.util.List;

// classe abstrata: nao existe usuario "generico", sempre e atleta, tecnico ou coordenador
public abstract class Usuario implements Notificavel {

    // atributo estatico e constante
    private static int contador = 0;
    public static final int MAX_NOTIFICACOES = 50;

    private int id;
    private String nome;
    private String email;
    private String senha;
    private List<String> notificacoes = new ArrayList<>();

    public Usuario(String nome, String email, String senha) {
        contador++;
        this.id = contador;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }

    // cada tipo de usuario implementa do seu jeito (polimorfismo)
    public abstract String getTipo();
    public abstract String getPermissoes();

    public boolean verificarSenha(String s) {
        return senha.equals(s);
    }

    @Override
    public void receberNotificacao(String msg) {
        if (notificacoes.size() >= MAX_NOTIFICACOES) {
            notificacoes.remove(0);
        }
        notificacoes.add(msg);
    }

    @Override
    public List<String> getNotificacoes() {
        return notificacoes;
    }

    public static int getTotalUsuarios() {
        return contador;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return nome + " (" + getTipo() + ")";
    }
}
