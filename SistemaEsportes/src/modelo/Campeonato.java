package modelo;

import excecoes.CampeonatoEncerradoException;
import excecoes.RegraNegocioException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Campeonato {

    private static int contador = 0;

    private int id;
    private String nome;
    private String modalidade;
    private String regulamento;
    private boolean encerrado = false;

    private List<Equipe> inscritas = new ArrayList<>();
    private List<Equipe> pendentes = new ArrayList<>(); // esperando aprovacao do coordenador
    private List<Jogo> jogos = new ArrayList<>();
    private List<LinhaClassificacao> tabela = new ArrayList<>();

    public Campeonato(String nome, String modalidade, String regulamento) {
        contador++;
        this.id = contador;
        this.nome = nome;
        this.modalidade = modalidade;
        this.regulamento = regulamento;
    }

    // regra: campeonato encerrado nao recebe inscricao
    public void solicitarInscricao(Equipe e) throws RegraNegocioException {
        if (encerrado) {
            throw new CampeonatoEncerradoException("O campeonato " + nome + " esta encerrado e nao aceita novas inscricoes");
        }
        if (!e.getModalidade().equalsIgnoreCase(modalidade)) {
            throw new RegraNegocioException("A equipe e de " + e.getModalidade() + " mas o campeonato e de " + modalidade);
        }
        if (inscritas.contains(e) || pendentes.contains(e)) {
            throw new RegraNegocioException("A equipe ja esta inscrita (ou aguardando aprovacao)");
        }
        pendentes.add(e);
    }

    public void aprovarInscricao(Equipe e) throws CampeonatoEncerradoException {
        if (encerrado) {
            throw new CampeonatoEncerradoException("O campeonato " + nome + " esta encerrado");
        }
        if (pendentes.remove(e)) {
            inscritas.add(e);
            tabela.add(new LinhaClassificacao(e));
            e.addHistorico("Participou do campeonato " + nome);
        }
    }

    public void rejeitarInscricao(Equipe e) {
        pendentes.remove(e);
    }

    // todos contra todos (so ida)
    public void gerarTabela() throws RegraNegocioException {
        if (!jogos.isEmpty()) {
            throw new RegraNegocioException("A tabela desse campeonato ja foi gerada");
        }
        if (inscritas.size() < 2) {
            throw new RegraNegocioException("Precisa de pelo menos 2 equipes aprovadas");
        }
        for (int i = 0; i < inscritas.size(); i++) {
            for (int j = i + 1; j < inscritas.size(); j++) {
                jogos.add(new Jogo(inscritas.get(i), inscritas.get(j)));
            }
        }
    }

    // adiciona um jogo manualmente (o construtor do Jogo da erro se faltar equipe)
    public Jogo adicionarJogo(Equipe e1, Equipe e2) throws RegraNegocioException {
        Jogo j = new Jogo(e1, e2);
        if (!inscritas.contains(e1) || !inscritas.contains(e2)) {
            throw new RegraNegocioException("As duas equipes precisam estar inscritas no campeonato");
        }
        jogos.add(j);
        return j;
    }

    public void registrarPlacar(Jogo j, int g1, int g2) throws RegraNegocioException {
        if (!jogos.contains(j)) {
            throw new RegraNegocioException("Esse jogo nao e deste campeonato");
        }
        j.registrarPlacar(g1, g2);

        // atualiza a classificacao automaticamente
        for (LinhaClassificacao l : tabela) {
            if (l.getEquipe() == j.getEquipe1()) {
                l.atualizar(g1, g2);
            }
            if (l.getEquipe() == j.getEquipe2()) {
                l.atualizar(g2, g1);
            }
        }
        Collections.sort(tabela);
    }

    public void encerrar() {
        encerrado = true;
    }

    public String getTabelaTexto() {
        if (tabela.isEmpty()) {
            return "Nenhuma equipe inscrita ainda.";
        }
        String s = "CLASSIFICACAO - " + nome + "\n\n";
        int pos = 1;
        for (LinhaClassificacao l : tabela) {
            s += pos + ". " + l + "\n";
            pos++;
        }
        return s;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getModalidade() { return modalidade; }
    public String getRegulamento() { return regulamento; }
    public void setRegulamento(String r) { this.regulamento = r; }
    public boolean isEncerrado() { return encerrado; }
    public List<Equipe> getInscritas() { return inscritas; }
    public List<Equipe> getPendentes() { return pendentes; }
    public List<Jogo> getJogos() { return jogos; }
    public List<LinhaClassificacao> getTabela() { return tabela; }

    @Override
    public String toString() {
        String s = nome + " [" + modalidade + "] - ";
        if (encerrado) {
            s += "ENCERRADO";
        } else {
            s += "ABERTO";
        }
        return s + " - " + inscritas.size() + " equipes";
    }
}
