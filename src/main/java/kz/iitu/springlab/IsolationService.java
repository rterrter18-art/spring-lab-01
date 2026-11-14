package kz.iitu.springlab;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Service
public class IsolationService {

    private final JdbcTemplate jdbcTemplate;

    public IsolationService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void readCommitted() {
        System.out.println("READ_COMMITTED balance: " + readBalance());
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public void repeatableRead() {
        System.out.println("REPEATABLE_READ balance: " + readBalance());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BigDecimal[] compareReadCommitted(
            CountDownLatch firstRead,
            CountDownLatch updateCompleted) {

        return readTwice(firstRead, updateCompleted);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public BigDecimal[] compareRepeatableRead(
            CountDownLatch firstRead,
            CountDownLatch updateCompleted) {

        return readTwice(firstRead, updateCompleted);
    }

    private BigDecimal[] readTwice(
            CountDownLatch firstRead,
            CountDownLatch updateCompleted) {

        BigDecimal before = readBalance();
        firstRead.countDown();

        try {
            if (!updateCompleted.await(10, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Timed out waiting for database update"
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }

        BigDecimal after = readBalance();

        return new BigDecimal[]{before, after};
    }

    private BigDecimal readBalance() {
        return jdbcTemplate.queryForObject(
                "SELECT balance FROM accounts WHERE id = ?",
                BigDecimal.class,
                1L
        );
    }
}