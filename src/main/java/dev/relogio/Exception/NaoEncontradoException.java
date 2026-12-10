package dev.relogio.Exception;

public class NaoEncontradoException extends RuntimeException{
    public NaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
