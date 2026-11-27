package modelo;

import excecoes.AtletaJaTemEquipeException;
import interfaces.Pontuavel;
import java.util.ArrayList;
import java.util.List;

public class Equipe implements Pontuavel {

    private static int contador = 0;
    public static final int MIN_ATLETAS = 5;

    private int id;
    private String nome;
    private String modalidade;
    private String horarioTreino; // manha, tarde ou noite
    private Tecnico tecnico;
    private boolean ativa = true;

    private List<Atleta> atletas = new ArrayList<>();
    private List<Atleta> solicitacoes = new ArrayList<>(); // atletas pedindo vaga
    private List<String> historico = new ArrayList<>();

    private int pontos = 0;
    private int jogos = 0;
    private int vitorias = 0;
    private int empates = 0;
    private int derrotas = 0;
    private int golsPro = 0;
    private int golsContra = 0;

    public Equipe(String nome, String modalidade, String horarioTreino, Tecnico tecnico) {
        contador++;
        this.id = contador;
        this.nome = nome;
        this.modalidade = modalidade;
        this.horarioTreino = horarioTreino;
        this.tecnico = tecnico;
    }

    // regra: atleta nao pode estar em duas equipes da mesma modalidade
    public void adicionarAtleta(Atleta a) throws AtletaJaTemEquipeException {
        if (a.temEquipeNaModalidade(modalidade)) {
            throw new AtletaJaTemEquipeException("O atleta " + a.getNome() + " ja esta em uma equipe de " + modalidade);
        }
        atletas.add(a);
        a.addEquipe(this);
    }

    public void removerAtleta(Atleta a) {
        if (atletas.remove(a)) {
            a.removeEquipe(this);
        }
    }

    public boolean precisaReforco() {
        return atletas.size() < MIN_ATLETAS;
    }

    public double nivelMedio() {
        if (atletas.isEmpty()) {
            return 0;
        }
        int soma = 0;
        for (Atleta a : atletas) {
            soma += a.getNivel();
        }
        return (double) soma / atletas.size();
    }

    // atualiza as estatisticas depois de um jogo
    public void registrarResultado(int gp, int gc) {
        jogos++;
        golsPro += gp;
        golsContra += gc;
        if (gp > gc) {
            vitorias++;
            pontos += 3;
        } else if (gp == gc) {
            empates++;
            pontos += 1;
        } else {
            derrotas++;
        }
    }

    public String getEstatisticas() {
        return "Equipe: " + nome + "\nJogos: " + jogos + "\nVitorias: " + vitorias + "\nEmpates: " + empates
                + "\nDerrotas: " + derrotas + "\nGols pro: " + golsPro + "\nGols contra: " + golsContra
                + "\nPontos: " + pontos;
    }

    public void addHistorico(String texto) {
        historico.add(texto);
    }

    public int getId() { return id; }
    @Override
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getModalidade() { return modalidade; }
    public String getHorarioTreino() { return horarioTreino; }
    public Tecnico getTecnico() { return tecnico; }
    public void setTecnico(Tecnico t) { this.tecnico = t; }
    public boolean isAtiva() { return ativa; }
    public void setAtiva(boolean ativa) { this.ativa = ativa; }
    public List<Atleta> getAtletas() { return atletas; }
    public List<Atleta> getSolicitacoes() { return solicitacoes; }
    public List<String> getHistorico() { return historico; }

    @Override
    public int getPontos() { return pontos; }

    @Override
    public String toString() {
        return nome + " [" + modalidade + "] - " + atletas.size() + " atletas";
    }
}
