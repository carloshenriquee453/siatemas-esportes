package modelo;

import java.util.ArrayList;
import java.util.List;

public class Tecnico extends Usuario {

    private List<Equipe> equipes = new ArrayList<>();

    public Tecnico(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    @Override
    public String getTipo() {
        return "Tecnico";
    }

    @Override
    public String getPermissoes() {
        return "Criar e gerenciar equipes, convocar atletas, escalar, reservar espacos";
    }

    public void addEquipe(Equipe e) {
        equipes.add(e);
    }

    public List<Equipe> getEquipes() {
        return equipes;
    }
}
