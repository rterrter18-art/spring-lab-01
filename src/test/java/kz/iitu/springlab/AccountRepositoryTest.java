package kz.iitu.springlab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class AccountRepositoryTest {

    @Autowired
    private AccountRepository repository;

    @Test
    void shouldFindAllAccounts() {
        List<Account> accounts = repository.findAll();

        assertFalse(accounts.isEmpty());
    }

    @Test
    void shouldFindAccountById() {
        Account account = repository.findAll().get(0);

        assertTrue(
                repository.findById(account.getId()).isPresent()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownId() {
        assertTrue(
                repository.findById(-1L).isEmpty()
        );
    }

    @Test
    void shouldUpdateAccountBalance() {
        Account account = repository.findAll().get(0);

        BigDecimal oldBalance = account.getBalance();

        account.credit(new BigDecimal("100.00"));

        Account saved = repository.saveAndFlush(account);

        assertEquals(
                0,
                oldBalance.add(new BigDecimal("100.00"))
                        .compareTo(saved.getBalance())
        );
    }
}