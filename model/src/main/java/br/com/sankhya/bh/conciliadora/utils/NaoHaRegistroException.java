package br.com.sankhya.bh.conciliadora.utils;

public class NaoHaRegistroException extends Exception{
    public NaoHaRegistroException(String erroPagamentosRegistrosNaoEncontrados) {
        super(erroPagamentosRegistrosNaoEncontrados);
    }
}
