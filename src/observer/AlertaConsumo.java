package observer;

import composite.Dispositivo;
import composite.ElementoCasa;

public class AlertaConsumo implements ObservadorCasa {
    private final ElementoCasa casa;
    private final double limite;
    private boolean acima;

    public AlertaConsumo(ElementoCasa casa, double limite) {
        this.casa = casa;
        this.limite = limite;
        this.acima = casa.consumoWatts() > limite;
    }

    @Override
    public void dispositivoMudou(Dispositivo d) {
        boolean agoraAcima = casa.consumoWatts() > limite;
        if (agoraAcima && !acima) {
            System.out.println("ALERTA: consumo acima de " + (long) limite + " W!");
        }
        acima = agoraAcima;
    }
}
