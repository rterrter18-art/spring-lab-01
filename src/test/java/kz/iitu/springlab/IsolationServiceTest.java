package kz.iitu.springlab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class IsolationServiceTest {

    @Autowired
    private IsolationService isolationService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void testReadCommitted() {
        isolationService.readCommitted();
        System.out.println("READ_COMMITTED TEST PASSED!");
    }

    @Test
    void testRepeatableRead() {
        isolationService.repeatableRead();
        System.out.println("REPEATABLE_READ TEST PASSED!");
    }

    @Test
    void testIsolationDifference() throws Exception {

        BigDecimal originalBalance = jdbcTemplate.queryForObject(
                "SELECT balance FROM accounts WHERE id = 1",
                BigDecimal.class
        );

        ExecutorService executor = Executors.newSingleThreadExecutor();

        try {
            BigDecimal[] readCommitted = runScenario(
                    executor,
                    true,
                    originalBalance.add(new BigDecimal("100.00"))
            );

            assertEquals(0, readCommitted[0].compareTo(originalBalance));
            assertEquals(0, readCommitted[1].compareTo(
                    originalBalance.add(new BigDecimal("100.00"))
            ));

            System.out.println("READ_COMMITTED:");
            System.out.println("First read: " + readCommitted[0]);
            System.out.println("Second read: " + readCommitted[1]);

            BigDecimal[] repeatableRead = runScenario(
                    executor,
                    false,
                    originalBalance.add(new BigDecimal("200.00"))
            );

            BigDecimal expected = originalBalance.add(
                    new BigDecimal("100.00")
            );

            assertEquals(0, repeatableRead[0].compareTo(expected));
            assertEquals(0, repeatableRead[1].compareTo(expected));

            System.out.println("REPEATABLE_READ:");
            System.out.println("First read: " + repeatableRead[0]);
            System.out.println("Second read: " + repeatableRead[1]);

            System.out.println("ISOLATION DIFFERENCE TEST PASSED!");

        } finally {
            transactionTemplate.execute(status -> {
                jdbcTemplate.update(
                        "UPDATE accounts SET balance = ? WHERE id = 1",
                        originalBalance
                );
                return null;
            });

            executor.shutdownNow();
        }
    }

    private BigDecimal[] runScenario(
            ExecutorService executor,
            boolean readCommitted,
            BigDecimal newBalance
    ) throws Exception {

        CountDownLatch firstRead = new CountDownLatch(1);
        CountDownLatch updateCompleted = new CountDownLatch(1);

        Future<BigDecimal[]> future = executor.submit(() -> {
            if (readCommitted) {
                return isolationService.compareReadCommitted(
                        firstRead, updateCompleted
                );
            } else {
                return isolationService.compareRepeatableRead(
                        firstRead, updateCompleted
                );
            }
        });

        try {
            assertTrue(firstRead.await(10, TimeUnit.SECONDS));

            transactionTemplate.execute(status -> {
                jdbcTemplate.update(
                        "UPDATE accounts SET balance = ? WHERE id = 1",
                        newBalance
                );
                return null;
            });

            updateCompleted.countDown();

            return future.get(15, TimeUnit.SECONDS);

        } finally {
            updateCompleted.countDown();
        }
    }
}