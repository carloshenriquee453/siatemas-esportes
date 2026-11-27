package modelo;

public class Piscina extends Espaco {
    private int raias;

    public Piscina(String nome, String localizacao, int capacidade, int abre, int fecha, int raias) {
        super(nome, localizacao, capacidade, abre, fecha);
        this.raias = raias;
    }

    @Override
    public String getTipo() { return "Piscina"; }

    @Override
    public String getDetalhes() { return "Raias: " + raias; }
}
