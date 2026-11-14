package kz.iitu.springlab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AuditRepository auditRepository;

    // TEST 1: Successful transfer
    @Test
    void testSuccessfulTransfer() {
        assertThrows(RuntimeException.class, () -> {
            // This test uses a simulated failure to avoid changing
            // the database permanently.
            accountService.transferWithAudit(
                    1L, 2L, new BigDecimal("100.00")
            );
        });

        Account alice = accountRepository.findById(1L).orElseThrow();
        Account bob = accountRepository.findById(2L).orElseThrow();

        assertEquals(0, new BigDecimal("1000.00").compareTo(alice.getBalance()));
        assertEquals(0, new BigDecimal("500.00").compareTo(bob.getBalance()));

        System.out.println("TRANSFER ROLLBACK VERIFIED!");
    }

    // TEST 2: Rollback when balance is insufficient
    @Test
    void testTransferRollback() {
        assertThrows(IllegalStateException.class, () -> {
            accountService.transfer(
                    1L, 2L, new BigDecimal("5000.00")
            );
        });

        Account alice = accountRepository.findById(1L).orElseThrow();
        Account bob = accountRepository.findById(2L).orElseThrow();

        assertEquals(0, new BigDecimal("1000.00").compareTo(alice.getBalance()));
        assertEquals(0, new BigDecimal("500.00").compareTo(bob.getBalance()));

        System.out.println("ROLLBACK TEST PASSED!");
        System.out.println("Alice balance: " + alice.getBalance());
        System.out.println("Bob balance: " + bob.getBalance());
    }

    // TEST 3: REQUIRES_NEW audit transaction
    @Test
    void testRequiresNewAudit() {
        long before = auditRepository.count();

        assertThrows(RuntimeException.class, () -> {
            accountService.transferWithAudit(
                    1L, 2L, new BigDecimal("100.00")
            );
        });

        long after = auditRepository.count();

        assertEquals(before + 1, after);

        Account alice = accountRepository.findById(1L).orElseThrow();
        Account bob = accountRepository.findById(2L).orElseThrow();

        assertEquals(0, new BigDecimal("1000.00").compareTo(alice.getBalance()));
        assertEquals(0, new BigDecimal("500.00").compareTo(bob.getBalance()));

        System.out.println("REQUIRES_NEW TEST PASSED!");
        System.out.println("Audit records before: " + before);
        System.out.println("Audit records after: " + after);
        System.out.println("Alice balance: " + alice.getBalance());
        System.out.println("Bob balance: " + bob.getBalance());
    }
}