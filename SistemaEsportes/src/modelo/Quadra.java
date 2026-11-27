package modelo;

public class Quadra extends Espaco {
    private String piso;

    public Quadra(String nome, String localizacao, int capacidade, int abre, int fecha, String piso) {
        super(nome, localizacao, capacidade, abre, fecha);
        this.piso = piso;
    }

    @Override
    public String getTipo() { return "Quadra"; }

    @Override
    public String getDetalhes() { return "Piso: " + piso; }
}
