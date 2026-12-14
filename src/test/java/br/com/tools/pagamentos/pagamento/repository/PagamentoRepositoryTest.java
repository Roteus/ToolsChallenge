package br.com.tools.pagamentos.pagamento.repository;

import br.com.tools.pagamentos.pagamento.model.Pagamento;
import br.com.tools.pagamentos.pagamento.model.StatusTransacao;
import br.com.tools.pagamentos.pagamento.model.TipoPagamento;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;

import static br.com.tools.pagamentos.pagamento.PagamentoFixture.ID;
import static br.com.tools.pagamentos.pagamento.PagamentoFixture.umPagamento;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class PagamentoRepositoryTest {

    @Autowired
    private PagamentoRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void devePersistirERecuperarTodosOsCampos() {
        Pagamento original = umPagamento().comFormaPagamento(TipoPagamento.PARCELADO_LOJA, 3).build();

        repository.saveAndFlush(original);
        entityManager.clear();

        Pagamento recuperado = repository.findById(ID).orElseThrow();
        assertThat(recuperado)
                .usingRecursiveComparison()
                .ignoringFields("versao")
                .isEqualTo(original);
    }

    @Test
    void naoDevePermitirDoisPagamentosComOMesmoId() {
        repository.saveAndFlush(umPagamento().build());
        entityManager.clear();

        assertThatThrownBy(() -> repository.saveAndFlush(umPagamento().build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveGravarOEstorno() {
        repository.saveAndFlush(umPagamento().build());
        entityManager.clear();

        Pagamento pagamento = repository.findById(ID).orElseThrow();
        pagamento.estornar();
        repository.saveAndFlush(pagamento);
        entityManager.clear();

        assertThat(repository.findById(ID).orElseThrow().getStatus()).isEqualTo(StatusTransacao.CANCELADO);
    }

    @Test
    void deveRejeitarAlteracaoBaseadaEmVersaoDesatualizada() {
        repository.saveAndFlush(umPagamento().build());
        entityManager.clear();

        Pagamento copiaDesatualizada = repository.findById(ID).orElseThrow();
        entityManager.detach(copiaDesatualizada);

        Pagamento copiaAtual = repository.findById(ID).orElseThrow();
        copiaAtual.estornar();
        repository.saveAndFlush(copiaAtual);

        copiaDesatualizada.estornar();
        assertThatThrownBy(() -> repository.saveAndFlush(copiaDesatualizada))
                .isInstanceOf(OptimisticLockingFailureException.class);
    }
}
