package composite;

public class ArCondicionado extends Dispositivo {
    private int temperatura = 24;

    public ArCondicionado(String nome) {
        super(nome, 1200);
    }

    public int getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(int temperatura) {
        this.temperatura = temperatura;
    }
}
