import command.*;
import composite.*;
import observer.AlertaConsumo;
import observer.LogEventos;
import observer.PainelConsumo;

import java.util.ArrayList;
import java.util.List;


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
