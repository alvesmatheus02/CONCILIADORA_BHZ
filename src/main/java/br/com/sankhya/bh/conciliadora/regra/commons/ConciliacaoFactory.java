package br.com.sankhya.bh.conciliadora.regra.commons;

import br.com.sankhya.bh.conciliadora.regra.models.apoio.*;
import br.com.sankhya.bh.conciliadora.regra.models.regra.*;

public class ConciliacaoFactory {

    public static ChainResponsability getEnvioVenda(){
        return new Venda();
    }

    public static ChainResponsability getPaginacaoPagamento(){
        return new PaginacaoPagamento();
    }

    public static ChainResponsability gePaginacaoCancelamento(){
        return new PaginacaoPagamento();
    }

    public static ChainResponsability getBuscaPagamento(){
        return new BuscaPagamento();
    }

    public static ChainResponsability getRastreio(){
        return new Rastreio();
    }

    public static ChainResponsability getNovoFinanceiro(){
        return new TaxaAluguel();
    }

    public static ChainResponsability getLocacaoPontoVenda(){
        return new LocacaoPontoVenda();
    }

    public static ChainResponsability getBaixa(){
        return new Baixa();
    }

    public static ChainResponsability getConciliacao(){
        return new Conciliacao();
    }

    public static ChainResponsability getLogger(){
        return new Logger();
    }

    public static ChainResponsability getLoggerPagamento(){
        return new LoggerPagamento();
    }

    public static ChainResponsability getBuscaCancelamento(){
        return new BuscaCancelamento();
    }

    public static ChainResponsability getLoggerAluguelPontoVenda(){
        return new LoggerAluguelPontoVenda();
    }

    public static ChainResponsability getCancelamento(){
        return new Cancelamento();
    }

    public static ChainResponsability getLoggerCancelamento(){
        return new LoggerCancelamento();
    }
}
