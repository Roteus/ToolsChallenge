package br.com.tools.pagamentos.pagamento.mapper;

import br.com.tools.pagamentos.pagamento.dto.request.DescricaoRequest;
import br.com.tools.pagamentos.pagamento.dto.request.FormaPagamentoRequest;
import br.com.tools.pagamentos.pagamento.dto.request.PagamentoRequest;
import br.com.tools.pagamentos.pagamento.dto.request.TransacaoRequest;
import br.com.tools.pagamentos.pagamento.dto.response.DescricaoResponse;
import br.com.tools.pagamentos.pagamento.dto.response.FormaPagamentoResponse;
import br.com.tools.pagamentos.pagamento.dto.response.PagamentoResponse;
import br.com.tools.pagamentos.pagamento.dto.response.TransacaoResponse;
import br.com.tools.pagamentos.pagamento.exception.DataHoraInvalidaException;
import br.com.tools.pagamentos.pagamento.model.FormaPagamento;
import br.com.tools.pagamentos.pagamento.model.Pagamento;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.model.TipoPagamento;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;

@Component
public class PagamentoMapper {

    // STRICT rejeita datas como 31/02; ano fixo em 4 dígitos
    static final DateTimeFormatter FORMATO_DATA_HORA = new DateTimeFormatterBuilder()
            .appendPattern("dd/MM/")
            .appendValue(ChronoField.YEAR, 4)
            .appendPattern(" HH:mm:ss")
            .toFormatter()
            .withResolverStyle(ResolverStyle.STRICT);

    public SolicitacaoPagamento toSolicitacao(PagamentoRequest request) {
        TransacaoRequest transacao = request.transacao();
        DescricaoRequest descricao = transacao.descricao();
        FormaPagamentoRequest formaPagamento = transacao.formaPagamento();

        return new SolicitacaoPagamento(
                transacao.id(),
                transacao.cartao(),
                new BigDecimal(descricao.valor()),
                converterDataHora(descricao.dataHora()),
                descricao.estabelecimento(),
                new FormaPagamento(
                        TipoPagamento.fromDescricao(formaPagamento.tipo()),
                        Integer.parseInt(formaPagamento.parcelas())));
    }

    public PagamentoResponse toResponse(Pagamento pagamento) {
        return new PagamentoResponse(new TransacaoResponse(
                pagamento.getCartao(),
                pagamento.getId(),
                new DescricaoResponse(
                        pagamento.getValor().toPlainString(),
                        FORMATO_DATA_HORA.format(pagamento.getDataHora()),
                        pagamento.getEstabelecimento(),
                        pagamento.getNsu(),
                        pagamento.getCodigoAutorizacao(),
                        pagamento.getStatus().name()),
                new FormaPagamentoResponse(
                        pagamento.getTipoPagamento().getDescricao(),
                        String.valueOf(pagamento.getParcelas()))));
    }

    private static LocalDateTime converterDataHora(String dataHora) {
        try {
            return LocalDateTime.parse(dataHora, FORMATO_DATA_HORA);
        } catch (DateTimeParseException e) {
            throw new DataHoraInvalidaException(
                    "dataHora inválida: use o formato dd/MM/aaaa HH:mm:ss com uma data existente");
        }
    }
}
