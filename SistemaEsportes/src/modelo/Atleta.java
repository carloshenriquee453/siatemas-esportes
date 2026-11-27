package modelo;

import interfaces.Pontuavel;
import java.util.ArrayList;
import java.util.List;

public class Atleta extends Usuario implements Pontuavel {

    private String modalidadeFavorita;
    private int nivel; // 1 a 10
    private String disponibilidade; // manha, tarde ou noite
    private boolean suspenso = false;

    private int pontos = 0;
    private int jogos = 0;
    private int vitorias = 0;

    private List<Equipe> equipes = new ArrayList<>();
    private List<String> historico = new ArrayList<>();

    public Atleta(String nome, String email, String senha, String modalidadeFavorita, int nivel, String disponibilidade) {
        super(nome, email, senha);
        this.modalidadeFavorita = modalidadeFavorita;
        this.nivel = nivel;
        this.disponibilidade = disponibilidade;
    }

    @Override
    public String getTipo() {
        return "Atleta";
    }

    @Override
    public String getPermissoes() {
        return "Ver campeonatos, pedir vaga em equipes, ver jogos e estatisticas";
    }

    public boolean temEquipeNaModalidade(String modalidade) {
        for (Equipe e : equipes) {
            if (e.getModalidade().equalsIgnoreCase(modalidade)) {
                return true;
            }
        }
        return false;
    }

    public void addEquipe(Equipe e) {
        equipes.add(e);
        historico.add("Entrou na equipe " + e.getNome() + " (" + e.getModalidade() + ")");
    }

    public void removeEquipe(Equipe e) {
        equipes.remove(e);
        historico.add("Saiu da equipe " + e.getNome() + " (" + e.getModalidade() + ")");
    }

    // chamado quando o atleta joga uma partida (foi escalado)
    public void registrarJogo(int resultado, String descricao) {
        // resultado: 1 = vitoria, 0 = empate, -1 = derrota
        jogos++;
        if (resultado == 1) {
            vitorias++;
            pontos += 3;
        } else if (resultado == 0) {
            pontos += 1;
        }
        historico.add(descricao);
    }

    public String getEstatisticas() {
        return "Jogos: " + jogos + "\nVitorias: " + vitorias + "\nDerrotas/Empates: " + (jogos - vitorias)
                + "\nPontos: " + pontos + "\nNivel: " + nivel;
    }

    public String getModalidadeFavorita() { return modalidadeFavorita; }
    public void setModalidadeFavorita(String m) { this.modalidadeFavorita = m; }
    public int getNivel() { return nivel; }
    public void setNivel(int nivel) { this.nivel = nivel; }
    public String getDisponibilidade() { return disponibilidade; }
    public void setDisponibilidade(String d) { this.disponibilidade = d; }
    public boolean isSuspenso() { return suspenso; }
    public void setSuspenso(boolean s) { this.suspenso = s; }
    public List<Equipe> getEquipes() { return equipes; }
    public List<String> getHistorico() { return historico; }
    public int getJogos() { return jogos; }

    @Override
    public int getPontos() { return pontos; }

    @Override
    public String toString() {
        String s = getNome() + " - " + modalidadeFavorita + " (nivel " + nivel + ")";
        if (suspenso) {
            s += " [SUSPENSO]";
        }
        return s;
    }
}
