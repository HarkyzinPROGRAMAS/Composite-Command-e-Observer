package command;

import java.util.ArrayDeque;
import java.util.Deque;

public class ControleRemoto {
    private final Comando[] botoes = new Comando[6];
    private final Deque<Comando> historico = new ArrayDeque<>();
    private final Deque<Comando> refazer = new ArrayDeque<>();

    public void definirBotao(int numero, Comando comando) {
        if (numero < 0 || numero >= botoes.length) {
            System.out.println("Aviso: botão inválido.");
            return;
        }
        botoes[numero] = comando;
    }

    public void pressionar(int numero) {
        if (numero < 0 || numero >= botoes.length || botoes[numero] == null) {
            System.out.println("Aviso: botão vazio ou inválido.");
            return;
        }
        Comando comando = botoes[numero];
        comando.executar();
        historico.push(comando);
        refazer.clear();
    }

    public void desfazer() {
        if (historico.isEmpty()) {
            System.out.println("Aviso: não há nada para desfazer.");
            return;
        }
        Comando comando = historico.pop();
        comando.desfazer();
        refazer.push(comando);
    }

    public void refazer() {
        if (refazer.isEmpty()) {
            System.out.println("Aviso: não há nada para refazer.");
            return;
        }
        Comando comando = refazer.pop();
        comando.executar();
        historico.push(comando);
    }
}
