 package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PersistTransactionUseCaseTest {

    @Test
    void deveRejeitarValorZeroOuNegativo() {
        var repo = mock(TransactionRepository.class);
        var useCase = new PersistTransactionUseCase(repo);
        var entrada = new PersistTransactionInput("Mercado", 0L, Category.GROCERIES);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(entrada));
        verify(repo, never()).save(any());
    }

    @Test
    void deveRejeitarDescricaoVaziaOuComEspacos() {
        var repo = mock(TransactionRepository.class);
        var useCase = new PersistTransactionUseCase(repo);
        var entrada = new PersistTransactionInput("   ", 1500L, Category.GROCERIES);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(entrada));
        verify(repo, never()).save(any());
    }

    @Test
    void deveRejeitarDescricaoNula() {
        var repo = mock(TransactionRepository.class);
        var useCase = new PersistTransactionUseCase(repo);
        var entrada = new PersistTransactionInput(null, 1500L, Category.GROCERIES);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(entrada));
        verify(repo, never()).save(any());
    }

    @Test
    void deveSalvarQuandoDadosValidos() {
        var repo = mock(TransactionRepository.class);
        var useCase = new PersistTransactionUseCase(repo);
        var entrada = new PersistTransactionInput("Mercado", 1500L, Category.GROCERIES);

        when(repo.save(any())).thenReturn(new Transaction("Mercado", 1500L, Category.GROCERIES));

        useCase.execute(entrada);
        verify(repo).save(any());
    }
}

