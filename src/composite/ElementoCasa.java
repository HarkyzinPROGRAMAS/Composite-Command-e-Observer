package composite;

import observer.ObservadorCasa;

import java.util.List;

public interface ElementoCasa {
    String nome();

    void ligar();

    void desligar();

    double consumoWatts();

    void exibir(int nivel);

    void inscreverEmTodos(ObservadorCasa observador);

    List<Dispositivo> dispositivos();
}
