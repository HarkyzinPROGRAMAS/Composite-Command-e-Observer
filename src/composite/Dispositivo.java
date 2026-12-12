package composite;

import observer.ObservadorCasa;

import java.util.ArrayList;
import java.util.List;

public abstract class Dispositivo implements ElementoCasa {
    private final String nome;
    private final double potencia;
    private boolean ligado;
    private final List<ObservadorCasa> observadores = new ArrayList<>();

    protected Dispositivo(String nome, double potencia) {
        this.nome = nome;
        this.potencia = potencia;
        this.ligado = false;
    }

    @Override
    public String nome() {
        return nome;
    }

    public double potencia() {
        return potencia;
    }

    public boolean estaLigado() {
        return ligado;
    }

    public void inscrever(ObservadorCasa observador) {
        if (observador != null && !observadores.contains(observador)) observadores.add(observador);
    }

    public void cancelar(ObservadorCasa observador) {
        observadores.remove(observador);
    }

    private void notificar() {

        for (ObservadorCasa observador : new ArrayList<>(observadores)) {
            observador.dispositivoMudou(this);
        }
    }

    @Override
    public void ligar() {
        if (!ligado) {
            ligado = true;
            notificar();
        }
    }

    @Override
    public void desligar() {
        if (ligado) {
            ligado = false;
            notificar();
        }
    }

    @Override
    public double consumoWatts() {
        return ligado ? potencia : 0.0;
    }

    @Override
    public void exibir(int nivel) {
        System.out.println(Util.recuo(nivel) + nome + " [" + (ligado ? "ligado" : "desligado") + "]");
    }

    @Override
    public void inscreverEmTodos(ObservadorCasa observador) {
        inscrever(observador);
    }

    @Override
    public List<Dispositivo> dispositivos() {
        List<Dispositivo> lista = new ArrayList<>();
        lista.add(this);
        return lista;
    }
}
