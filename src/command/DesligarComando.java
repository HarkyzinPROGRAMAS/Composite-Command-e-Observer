package command;

import composite.ElementoCasa;

public class DesligarComando extends ComandoEstado {
    public DesligarComando(ElementoCasa alvo) {
        super(alvo);
    }

    @Override
    public void executar() {
        guardarEstados();
        alvo.desligar();
    }

    @Override
    public String descricao() {
        return "Desligar " + alvo.nome();
    }
}
