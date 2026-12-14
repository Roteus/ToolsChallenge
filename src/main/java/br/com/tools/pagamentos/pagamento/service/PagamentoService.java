package br.com.tools.pagamentos.pagamento.service;

import br.com.tools.pagamentos.pagamento.exception.EstornoNaoEncontradoException;
import br.com.tools.pagamentos.pagamento.exception.EstornoNaoPermitidoException;
import br.com.tools.pagamentos.pagamento.exception.IdTransacaoDuplicadoException;
import br.com.tools.pagamentos.pagamento.exception.PagamentoNaoEncontradoException;
import br.com.tools.pagamentos.pagamento.model.Autorizacao;
import br.com.tools.pagamentos.pagamento.model.Pagamento;
import br.com.tools.pagamentos.pagamento.model.SolicitacaoPagamento;
import br.com.tools.pagamentos.pagamento.repository.PagamentoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagamentoService {

    private static final Logger log = LoggerFactory.getLogger(PagamentoService.class);
    private static final Sort ORDENACAO_PADRAO = Sort.by(Sort.Order.desc("dataHora"), Sort.Order.asc("id"));

    private final PagamentoRepository repository;
    private final Autorizador autorizador;

    public PagamentoService(PagamentoRepository repository, Autorizador autorizador) {
        this.repository = repository;
        this.autorizador = autorizador;
    }

    // sem @Transactional: não segura conexão durante a chamada ao autorizador
    public Pagamento pagar(SolicitacaoPagamento solicitacao) {
        String id = solicitacao.id();
        if (repository.existsById(id)) {
            throw idDuplicado(id);
        }

        Autorizacao autorizacao = autorizador.autorizar(solicitacao);
        try {
            Pagamento salvo = repository.saveAndFlush(new Pagamento(solicitacao, autorizacao));
            log.info("Pagamento {} registrado com status {}", salvo.getId(), salvo.getStatus());
            return salvo;
        } catch (DataIntegrityViolationException e) {
            // outra requisição com o mesmo id gravou primeiro
            if (repository.existsById(id)) {
                throw idDuplicado(id);
            }
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public Pagamento consultar(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new PagamentoNaoEncontradoException("Pagamento %s não encontrado".formatted(id)));
    }

    @Transactional(readOnly = true)
    public Page<Pagamento> listar(int pagina, int tamanho) {
        return repository.findAll(PageRequest.of(pagina, tamanho, ORDENACAO_PADRAO));
    }

    @Transactional
    public Pagamento estornar(String id) {
        Pagamento pagamento = consultar(id);
        pagamento.estornar();
        try {
            Pagamento estornado = repository.saveAndFlush(pagamento);
            log.info("Pagamento {} estornado", id);
            return estornado;
        } catch (OptimisticLockingFailureException e) {
            // outro estorno simultâneo venceu
            throw new EstornoNaoPermitidoException(
                    "Pagamento %s foi alterado por outra operação simultânea".formatted(id));
        }
    }

    @Transactional(readOnly = true)
    public Pagamento consultarEstorno(String id) {
        Pagamento pagamento = consultar(id);
        if (!pagamento.isEstornado()) {
            throw new EstornoNaoEncontradoException("Pagamento %s não possui estorno".formatted(id));
        }
        return pagamento;
    }

    private static IdTransacaoDuplicadoException idDuplicado(String id) {
        return new IdTransacaoDuplicadoException("Já existe uma transação com o id %s".formatted(id));
    }
}
