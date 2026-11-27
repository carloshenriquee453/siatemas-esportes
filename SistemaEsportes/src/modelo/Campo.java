package modelo;

public class Campo extends Espaco {
    private String grama;

    public Campo(String nome, String localizacao, int capacidade, int abre, int fecha, String grama) {
        super(nome, localizacao, capacidade, abre, fecha);
        this.grama = grama;
    }

    @Override
    public String getTipo() { return "Campo"; }

    @Override
    public String getDetalhes() { return "Grama: " + grama; }
}
