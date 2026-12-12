package command;

import composite.Dispositivo;
import composite.ElementoCasa;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;

abstract class ComandoEstado implements Comando {
    protected final ElementoCasa alvo;
    private final Deque<Map<Dispositivo, Boolean>> pilhaEstados = new ArrayDeque<>();

    protected ComandoEstado(ElementoCasa alvo) {
        this.alvo = alvo;
    }

    protected void guardarEstados() {
        Map<Dispositivo, Boolean> estados = new LinkedHashMap<>();
        for (Dispositivo d : alvo.dispositivos()) estados.put(d, d.estaLigado());
        pilhaEstados.push(estados);
    }

    @Override
    public void desfazer() {
        if (pilhaEstados.isEmpty()) return;
        Map<Dispositivo, Boolean> estados = pilhaEstados.pop();
        for (Map.Entry<Dispositivo, Boolean> entrada : estados.entrySet()) {
            if (entrada.getValue()) entrada.getKey().ligar();
            else entrada.getKey().desligar();
        }
    }
}
