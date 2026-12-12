package command;

import composite.ArCondicionado;

import java.util.ArrayDeque;
import java.util.Deque;

public class AjustarTemperaturaComando implements Comando {
    private final ArCondicionado ar;
    private final int graus;
    private final Deque<Integer> temperaturasAnteriores = new ArrayDeque<>();

    public AjustarTemperaturaComando(ArCondicionado ar, int graus) {
        this.ar = ar;
        this.graus = graus;
    }

    @Override
    public void executar() {
        temperaturasAnteriores.push(ar.getTemperatura());
        ar.setTemperatura(graus);
    }

    @Override
    public void desfazer() {
        if (!temperaturasAnteriores.isEmpty()) ar.setTemperatura(temperaturasAnteriores.pop());
    }

    @Override
    public String descricao() {
        return "Ajustar ar para " + graus + " °C";
    }
}
