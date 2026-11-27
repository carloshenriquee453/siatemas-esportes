package modelo;

public class Ginasio extends Espaco {
    private boolean temArquibancada;

    public Ginasio(String nome, String localizacao, int capacidade, int abre, int fecha, boolean temArquibancada) {
        super(nome, localizacao, capacidade, abre, fecha);
        this.temArquibancada = temArquibancada;
    }

    @Override
    public String getTipo() { return "Ginasio"; }

    @Override
    public String getDetalhes() {
        if (temArquibancada) {
            return "Com arquibancada";
        }
        return "Sem arquibancada";
    }
}
