package modelo;

public class Coordenador extends Usuario {

    public Coordenador(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    @Override
    public String getTipo() {
        return "Coordenador";
    }

    @Override
    public String getPermissoes() {
        return "Administracao total: campeonatos, espacos, inscricoes, reservas e relatorios";
    }
}
