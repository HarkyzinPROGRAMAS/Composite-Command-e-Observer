package observer;

import composite.Dispositivo;
import composite.ElementoCasa;

public class PainelConsumo implements ObservadorCasa {
    private final ElementoCasa casa;

    public PainelConsumo(ElementoCasa casa) {
        this.casa = casa;
    }

    @Override
    public void dispositivoMudou(Dispositivo d) {
        System.out.println("Painel: consumo total = " + (long) casa.consumoWatts() + " W");
    }
}
