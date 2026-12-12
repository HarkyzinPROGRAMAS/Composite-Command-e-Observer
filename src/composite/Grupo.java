package composite;

import observer.ObservadorCasa;

import java.util.ArrayList;
import java.util.List;

public class Grupo implements ElementoCasa {
    private final String nome;
    private final List<ElementoCasa> filhos = new ArrayList<>();

    public Grupo(String nome) {
        this.nome = nome;
    }

    @Override
    public String nome() {
        return nome;
    }

    public void adicionar(ElementoCasa elemento) {
        if (elemento == null) throw new IllegalArgumentException("Elemento não pode ser nulo.");
        if (elemento == this)
            throw new IllegalArgumentException("Um grupo não pode ser adicionado dentro de si mesmo.");
        filhos.add(elemento);
    }

    public void remover(ElementoCasa elemento) {
        filhos.remove(elemento);
    }

    @Override
    public void ligar() {
        for (ElementoCasa filho : filhos) filho.ligar();
    }

    @Override
    public void desligar() {
        for (ElementoCasa filho : filhos) filho.desligar();
    }

    @Override
    public double consumoWatts() {
        double total = 0;
        for (ElementoCasa filho : filhos) total += filho.consumoWatts();
        return total;
    }

    @Override
    public void exibir(int nivel) {
        String recuo = Util.recuo(nivel);
        System.out.println(recuo + nome + " (" + formatar(consumoWatts()) + " W)");
        for (ElementoCasa filho : filhos) filho.exibir(nivel + 1);
    }

    @Override
    public void inscreverEmTodos(ObservadorCasa observador) {
        for (ElementoCasa filho : filhos) filho.inscreverEmTodos(observador);
    }

    @Override
    public List<Dispositivo> dispositivos() {
        List<Dispositivo> todos = new ArrayList<>();
        for (ElementoCasa filho : filhos) todos.addAll(filho.dispositivos());
        return todos;
    }

    private String formatar(double valor) {
        if (valor == Math.rint(valor)) return String.valueOf((long) valor);
        return String.valueOf(valor);
    }
}
