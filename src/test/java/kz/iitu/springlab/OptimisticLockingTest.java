package kz.iitu.springlab;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.OptimisticLockException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class OptimisticLockingTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void testOptimisticLocking() {

        EntityManager em1 = entityManagerFactory.createEntityManager();
        EntityManager em2 = entityManagerFactory.createEntityManager();

        try {
            // Екі транзакция бір аккаунтты оқиды
            Account account1 = em1.find(Account.class, 1L);
            Account account2 = em2.find(Account.class, 1L);

            assertNotNull(account1);
            assertNotNull(account2);

            System.out.println("Initial version: " + account1.getVersion());

            // Бірінші транзакция өзгерісті сақтайды
            em1.getTransaction().begin();

            account1.credit(new BigDecimal("100.00"));

            em1.getTransaction().commit();

            System.out.println("First transaction committed!");

            // Екінші транзакция ескі нұсқамен сақтауға тырысады
            em2.getTransaction().begin();

            account2.credit(new BigDecimal("200.00"));

            assertThrows(
                    OptimisticLockException.class,
                    () -> {
                        em2.flush();
                    }
            );

            System.out.println("OPTIMISTIC LOCK EXCEPTION DETECTED!");
            System.out.println("OPTIMISTIC LOCKING TEST PASSED!");

        } finally {

            if (em1.getTransaction().isActive()) {
                em1.getTransaction().rollback();
            }

            if (em2.getTransaction().isActive()) {
                em2.getTransaction().rollback();
            }

            em1.close();
            em2.close();
        }
    }
}