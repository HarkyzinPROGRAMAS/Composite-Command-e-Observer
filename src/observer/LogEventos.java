package observer;

import composite.Dispositivo;

import java.util.ArrayList;
import java.util.List;

public class LogEventos implements ObservadorCasa {
    private final List<String> eventos = new ArrayList<>();

    @Override
    public void dispositivoMudou(Dispositivo d) {
        eventos.add(d.nome() + ": " + (d.estaLigado() ? "ligado" : "desligado"));
    }

    public void imprimir() {
        System.out.println("\n=== LOG DE EVENTOS ===");
        for (String evento : eventos) System.out.println(evento);
    }
}
