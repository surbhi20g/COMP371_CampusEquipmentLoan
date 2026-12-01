package ca.ufv.comp371;

import ca.ufv.comp371.domain.*;
import ca.ufv.comp371.policy.*;
import ca.ufv.comp371.repository.*;
import ca.ufv.comp371.service.LoanService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    private LoanService service;
    private MemoryLoanRepository loans;

    @BeforeEach
    void setup() {
        var equipment = new MemoryEquipmentRepository();
        loans = new MemoryLoanRepository();

        service = new LoanService(
                equipment,
                loans,
                Map.of(
                        EquipmentCategory.LAPTOP,
                        new LaptopDurationPolicy(),
                        EquipmentCategory.CAMERA,
                        new ShortTermDurationPolicy(),
                        EquipmentCategory.PROJECTOR,
                        new ShortTermDurationPolicy()),
                Clock.fixed(
                        Instant.parse("2026-12-01T12:00:00Z"),
                        ZoneOffset.UTC));

        service.registerEquipment(
                "L001", "Dell Laptop", EquipmentCategory.LAPTOP);
        service.registerEquipment(
                "C001", "Camera", EquipmentCategory.CAMERA);
    }

    @Test
    void validRequestCreatesPendingLoan() {
        Loan loan = service.requestLoan("S001", "L001", 3);

        assertEquals(LoanStatus.PENDING, loan.status());
        assertEquals("S001", loan.studentId());
        assertTrue(loans.findById(loan.loanId()).isPresent());
    }

    @Test
    void invalidDurationIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.requestLoan("S001", "C001", 5));

        assertTrue(loans.findAll().isEmpty());
    }

    @Test
    void preventsDoubleApprovalForSameEquipment() {
        Loan first = service.requestLoan("S001", "L001", 3);
        Loan second = service.requestLoan("S002", "L001", 2);

        service.approveLoan(first.loanId());

        assertThrows(IllegalStateException.class,
                () -> service.approveLoan(second.loanId()));

        assertEquals(LoanStatus.PENDING,
                loans.findById(second.loanId()).orElseThrow().status());
    }

    @Test
    void enforcesCheckoutAndReturnStates() {
        Loan loan = service.requestLoan("S001", "L001", 3);

        assertThrows(IllegalStateException.class,
                () -> service.checkOutLoan(loan.loanId()));

        service.approveLoan(loan.loanId());

        assertThrows(IllegalStateException.class,
                () -> service.returnLoan(loan.loanId()));

        Loan checkedOut = service.checkOutLoan(loan.loanId());
        assertEquals(LoanStatus.CHECKED_OUT, checkedOut.status());

        Loan returned = service.returnLoan(loan.loanId());
        assertEquals(LoanStatus.RETURNED, returned.status());
    }

    // In-memory repositories isolate business logic from MongoDB.

    static class MemoryEquipmentRepository
            implements EquipmentRepository {

        private final Map<String, Equipment> data = new HashMap<>();

        public void save(Equipment e) {
            data.put(e.equipmentId(), e);
        }

        public Optional<Equipment> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        public List<Equipment> findAll() {
            return new ArrayList<>(data.values());
        }
    }

    static class MemoryLoanRepository implements LoanRepository {

        private final Map<String, Loan> data = new HashMap<>();

        public void save(Loan loan) {
            data.put(loan.loanId(), loan);
        }

        public Optional<Loan> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        public List<Loan> findAll() {
            return new ArrayList<>(data.values());
        }

        public List<Loan> findByEquipmentId(String equipmentId) {
            return data.values().stream()
                    .filter(loan ->
                            loan.equipmentId().equals(equipmentId))
                    .toList();
        }
    }
}
