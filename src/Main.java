import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;



class Util {
    static String recuo(int nivel) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < nivel; i++) sb.append("  ");
        return sb.toString();
    }
}

interface ElementoCasa {
    String nome();
    void ligar();
    void desligar();
    double consumoWatts();
    void exibir(int nivel);
    void inscreverEmTodos(ObservadorCasa observador);
    List<Dispositivo> dispositivos();
}

interface ObservadorCasa {
    void dispositivoMudou(Dispositivo dispositivo);
}

abstract class Dispositivo implements ElementoCasa {
    private final String nome;
    private final double potencia;
    private boolean ligado;
    private final List<ObservadorCasa> observadores = new ArrayList<>();

    protected Dispositivo(String nome, double potencia) {
        this.nome = nome;
        this.potencia = potencia;
        this.ligado = false;
    }

    @Override public String nome() { return nome; }
    public double potencia() { return potencia; }
    public boolean estaLigado() { return ligado; }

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

    @Override public void ligar() {
        if (!ligado) {
            ligado = true;
            notificar();
        }
    }

    @Override public void desligar() {
        if (ligado) {
            ligado = false;
            notificar();
        }
    }

    @Override public double consumoWatts() { return ligado ? potencia : 0.0; }

    @Override public void exibir(int nivel) {
        System.out.println(Util.recuo(nivel) + nome + " [" + (ligado ? "ligado" : "desligado") + "]");
    }

    @Override public void inscreverEmTodos(ObservadorCasa observador) { inscrever(observador); }

    @Override public List<Dispositivo> dispositivos() {
        List<Dispositivo> lista = new ArrayList<>();
        lista.add(this);
        return lista;
    }
}

class Lampada extends Dispositivo {
    public Lampada(String nome) { super(nome, 10); }
}

class Televisao extends Dispositivo {
    public Televisao(String nome) { super(nome, 100); }
}

class ArCondicionado extends Dispositivo {
    private int temperatura = 24;

    public ArCondicionado(String nome) { super(nome, 1200); }
    public int getTemperatura() { return temperatura; }
    public void setTemperatura(int temperatura) { this.temperatura = temperatura; }
}

class Grupo implements ElementoCasa {
    private final String nome;
    private final List<ElementoCasa> filhos = new ArrayList<>();

    public Grupo(String nome) { this.nome = nome; }
    @Override public String nome() { return nome; }

    public void adicionar(ElementoCasa elemento) {
        if (elemento == null) throw new IllegalArgumentException("Elemento não pode ser nulo.");
        if (elemento == this) throw new IllegalArgumentException("Um grupo não pode ser adicionado dentro de si mesmo.");
        filhos.add(elemento);
    }

    public void remover(ElementoCasa elemento) { filhos.remove(elemento); }

    @Override public void ligar() {
        for (ElementoCasa filho : filhos) filho.ligar();
    }

    @Override public void desligar() {
        for (ElementoCasa filho : filhos) filho.desligar();
    }

    @Override public double consumoWatts() {
        double total = 0;
        for (ElementoCasa filho : filhos) total += filho.consumoWatts();
        return total;
    }

    @Override public void exibir(int nivel) {
        String recuo = Util.recuo(nivel);
        System.out.println(recuo + nome + " (" + formatar(consumoWatts()) + " W)");
        for (ElementoCasa filho : filhos) filho.exibir(nivel + 1);
    }

    @Override public void inscreverEmTodos(ObservadorCasa observador) {
        for (ElementoCasa filho : filhos) filho.inscreverEmTodos(observador);
    }

    @Override public List<Dispositivo> dispositivos() {
        List<Dispositivo> todos = new ArrayList<>();
        for (ElementoCasa filho : filhos) todos.addAll(filho.dispositivos());
        return todos;
    }

    private String formatar(double valor) {
        if (valor == Math.rint(valor)) return String.valueOf((long) valor);
        return String.valueOf(valor);
    }
}

class PainelConsumo implements ObservadorCasa {
    private final ElementoCasa casa;
    public PainelConsumo(ElementoCasa casa) { this.casa = casa; }
    @Override public void dispositivoMudou(Dispositivo d) {
        System.out.println("Painel: consumo total = " + (long)casa.consumoWatts() + " W");
    }
}

class LogEventos implements ObservadorCasa {
    private final List<String> eventos = new ArrayList<>();
    @Override public void dispositivoMudou(Dispositivo d) {
        eventos.add(d.nome() + ": " + (d.estaLigado() ? "ligado" : "desligado"));
    }
    public void imprimir() {
        System.out.println("\n=== LOG DE EVENTOS ===");
        for (String evento : eventos) System.out.println(evento);
    }
}

class AlertaConsumo implements ObservadorCasa {
    private final ElementoCasa casa;
    private final double limite;
    private boolean acima;

    public AlertaConsumo(ElementoCasa casa, double limite) {
        this.casa = casa;
        this.limite = limite;
        this.acima = casa.consumoWatts() > limite;
    }

    @Override public void dispositivoMudou(Dispositivo d) {
        boolean agoraAcima = casa.consumoWatts() > limite;
        if (agoraAcima && !acima) {
            System.out.println("ALERTA: consumo acima de " + (long)limite + " W!");
        }
        acima = agoraAcima;
    }
}

interface Comando {
    void executar();
    void desfazer();
    String descricao();
}

abstract class ComandoEstado implements Comando {
    protected final ElementoCasa alvo;
    private final Deque<Map<Dispositivo, Boolean>> pilhaEstados = new ArrayDeque<>();

    protected ComandoEstado(ElementoCasa alvo) { this.alvo = alvo; }

    protected void guardarEstados() {
        Map<Dispositivo, Boolean> estados = new LinkedHashMap<>();
        for (Dispositivo d : alvo.dispositivos()) estados.put(d, d.estaLigado());
        pilhaEstados.push(estados);
    }

    @Override public void desfazer() {
        if (pilhaEstados.isEmpty()) return;
        Map<Dispositivo, Boolean> estados = pilhaEstados.pop();
        for (Map.Entry<Dispositivo, Boolean> entrada : estados.entrySet()) {
            if (entrada.getValue()) entrada.getKey().ligar();
            else entrada.getKey().desligar();
        }
    }
}

class LigarComando extends ComandoEstado {
    public LigarComando(ElementoCasa alvo) { super(alvo); }
    @Override public void executar() { guardarEstados(); alvo.ligar(); }
    @Override public String descricao() { return "Ligar " + alvo.nome(); }
}

class DesligarComando extends ComandoEstado {
    public DesligarComando(ElementoCasa alvo) { super(alvo); }
    @Override public void executar() { guardarEstados(); alvo.desligar(); }
    @Override public String descricao() { return "Desligar " + alvo.nome(); }
}

class AjustarTemperaturaComando implements Comando {
    private final ArCondicionado ar;
    private final int graus;
    private final Deque<Integer> temperaturasAnteriores = new ArrayDeque<>();

    public AjustarTemperaturaComando(ArCondicionado ar, int graus) {
        this.ar = ar;
        this.graus = graus;
    }
    @Override public void executar() {
        temperaturasAnteriores.push(ar.getTemperatura());
        ar.setTemperatura(graus);
    }
    @Override public void desfazer() {
        if (!temperaturasAnteriores.isEmpty()) ar.setTemperatura(temperaturasAnteriores.pop());
    }
    @Override public String descricao() { return "Ajustar ar para " + graus + " °C"; }
}

class MacroComando implements Comando {
    private final String nome;
    private final List<Comando> comandos;
    private final Deque<Integer> execucoes = new ArrayDeque<>();

    public MacroComando(String nome, List<Comando> comandos) {
        this.nome = nome;
        this.comandos = new ArrayList<>(comandos);
    }

    @Override public void executar() {
        int executados = 0;
        for (Comando comando : comandos) {
            comando.executar();
            executados++;
        }
        execucoes.push(executados);
    }

    @Override public void desfazer() {
        if (execucoes.isEmpty()) return;
        int executados = execucoes.pop();
        for (int i = executados - 1; i >= 0; i--) comandos.get(i).desfazer();
    }

    @Override public String descricao() { return nome; }
}

class ControleRemoto {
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

public class Main {
    private static void mostrarConsumo(String etapa, ElementoCasa casa) {
        System.out.println(etapa + " -> Consumo total: " + (long)casa.consumoWatts() + " W");
    }

    public static void main(String[] args) {
        
        Grupo casa = new Grupo("Casa");
        Grupo terreo = new Grupo("Térreo");
        Grupo sala = new Grupo("Sala");
        Grupo cozinha = new Grupo("Cozinha");
        Grupo andarSuperior = new Grupo("Andar superior");
        Grupo quarto = new Grupo("Quarto");

        Lampada lampadaSala = new Lampada("Lâmpada da sala");
        Televisao tvSala = new Televisao("TV da sala");
        Lampada lampadaCozinha = new Lampada("Lâmpada da cozinha");
        Lampada lampadaQuarto = new Lampada("Lâmpada do quarto");
        ArCondicionado ar = new ArCondicionado("Ar do quarto");

        sala.adicionar(lampadaSala);
        sala.adicionar(tvSala);
        cozinha.adicionar(lampadaCozinha);
        quarto.adicionar(lampadaQuarto);
        quarto.adicionar(ar);
        terreo.adicionar(sala);
        terreo.adicionar(cozinha);
        andarSuperior.adicionar(quarto);
        casa.adicionar(terreo);
        casa.adicionar(andarSuperior);

      
        PainelConsumo painel = new PainelConsumo(casa);
        LogEventos log = new LogEventos();
        AlertaConsumo alerta = new AlertaConsumo(casa, 1000);
        casa.inscreverEmTodos(painel);
        casa.inscreverEmTodos(log);
        casa.inscreverEmTodos(alerta);

        
        List<Comando> comandosBoaNoite = new ArrayList<>();
        comandosBoaNoite.add(new DesligarComando(terreo));
        comandosBoaNoite.add(new DesligarComando(lampadaQuarto));
        comandosBoaNoite.add(new AjustarTemperaturaComando(ar, 22));
        comandosBoaNoite.add(new LigarComando(ar));
        MacroComando boaNoite = new MacroComando("Cena Boa noite", comandosBoaNoite);

        ControleRemoto controle = new ControleRemoto();
        controle.definirBotao(0, new LigarComando(sala));
        controle.definirBotao(1, new LigarComando(lampadaCozinha));
        controle.definirBotao(2, boaNoite);
        controle.definirBotao(3, new AjustarTemperaturaComando(ar, 18));

        System.out.println("=== CASA INTELIGENTE ===");
        mostrarConsumo("1. Início", casa);

        controle.pressionar(0);
        mostrarConsumo("2. pressionar(0) - ligar sala", casa);

        controle.pressionar(1);
        mostrarConsumo("3. pressionar(1) - ligar cozinha", casa);

        controle.pressionar(2);
        mostrarConsumo("4. pressionar(2) - cena Boa noite", casa);
        System.out.println("Temperatura do ar: " + ar.getTemperatura() + " °C");

        controle.desfazer();
        mostrarConsumo("5. desfazer()", casa);
        System.out.println("Temperatura do ar: " + ar.getTemperatura() + " °C");

        controle.refazer();
        mostrarConsumo("6. refazer()", casa);
        System.out.println("Temperatura do ar: " + ar.getTemperatura() + " °C");

        controle.pressionar(3);
        mostrarConsumo("7. pressionar(3) - ajustar ar", casa);
        System.out.println("Temperatura do ar: " + ar.getTemperatura() + " °C");

        controle.desfazer();
        mostrarConsumo("8. desfazer()", casa);
        System.out.println("Temperatura do ar: " + ar.getTemperatura() + " °C");

        controle.desfazer();
        mostrarConsumo("9. desfazer() - desfazer cena", casa);

        controle.desfazer();
        mostrarConsumo("10a. desfazer() - desligar cozinha", casa);
        controle.desfazer();
        mostrarConsumo("10b. desfazer() - desligar sala", casa);

        controle.desfazer();
        mostrarConsumo("11. desfazer() extra", casa);

        log.imprimir();
    }
}
