package command;

import composite.ElementoCasa;

public class LigarComando extends ComandoEstado {
    public LigarComando(ElementoCasa alvo) {
        super(alvo);
    }

    @Override
    public void executar() {
        guardarEstados();
        alvo.ligar();
    }

    @Override
    public String descricao() {
        return "Ligar " + alvo.nome();
    }
}
