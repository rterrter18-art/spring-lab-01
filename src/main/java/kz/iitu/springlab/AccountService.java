package kz.iitu.springlab;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class AccountService {

    private final AccountRepository repository;
    private final AuditService auditService;

    public AccountService(AccountRepository repository,
                          AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {

        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Accounts must be different");
        }

        Account from = repository.findById(fromId).orElseThrow();
        Account to = repository.findById(toId).orElseThrow();

        from.debit(amount);
        to.credit(amount);

        repository.save(from);
        repository.save(to);
    }

    @Transactional
    public void transferWithAudit(Long fromId, Long toId,
                                  BigDecimal amount) {

        Account from = repository.findById(fromId).orElseThrow();
        Account to = repository.findById(toId).orElseThrow();

        from.debit(amount);
        to.credit(amount);

        repository.save(from);
        repository.save(to);

        // Separate transaction: REQUIRES_NEW
        auditService.saveAudit("Transfer attempted: " + amount);

        // Simulate failure of the main transaction
        throw new RuntimeException("Simulated transfer failure");
    }
}