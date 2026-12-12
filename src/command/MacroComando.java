package command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class MacroComando implements Comando {
    private final String nome;
    private final List<Comando> comandos;
    private final Deque<Integer> execucoes = new ArrayDeque<>();

    public MacroComando(String nome, List<Comando> comandos) {
        this.nome = nome;
        this.comandos = new ArrayList<>(comandos);
    }

    @Override
    public void executar() {
        int executados = 0;
        for (Comando comando : comandos) {
            comando.executar();
            executados++;
        }
        execucoes.push(executados);
    }

    @Override
    public void desfazer() {
        if (execucoes.isEmpty()) return;
        int executados = execucoes.pop();
        for (int i = executados - 1; i >= 0; i--) comandos.get(i).desfazer();
    }

    @Override
    public String descricao() {
        return nome;
    }
}
