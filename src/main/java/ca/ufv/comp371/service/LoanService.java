package ca.ufv.comp371.service;

import ca.ufv.comp371.domain.*;
import ca.ufv.comp371.repository.*;
import ca.ufv.comp371.policy.*;
import ca.ufv.comp371.event.LoanListener;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class LoanService {

    private final EquipmentRepository equipmentRepository;
    private final LoanRepository loanRepository;
    private final Map<EquipmentCategory, LoanDurationPolicy> policies;
    private final Clock clock;
    private final List<LoanListener> listeners = new ArrayList<>();

    public LoanService(
            EquipmentRepository equipmentRepository,
            LoanRepository loanRepository,
            Map<EquipmentCategory, LoanDurationPolicy> policies,
            Clock clock) {
        this.equipmentRepository = Objects.requireNonNull(equipmentRepository);
        this.loanRepository = Objects.requireNonNull(loanRepository);
        this.policies = Map.copyOf(policies);
        this.clock = Objects.requireNonNull(clock);
    }

    public void addListener(LoanListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void registerEquipment(String id, String name,
                                  EquipmentCategory category) {
        if (equipmentRepository.findById(id).isPresent()) {
            throw new IllegalArgumentException(
                    "Equipment ID already exists.");
        }
        equipmentRepository.save(new Equipment(id, name, category));
    }

    public List<Equipment> equipmentList() {
        return equipmentRepository.findAll();
    }

    public List<Loan> loanList() {
        return loanRepository.findAll();
    }

    // FR-01: Request equipment
    public Loan requestLoan(String studentId, String equipmentId,
                            int days) {

        new Student(studentId);

        Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Equipment not found."));

        LoanDurationPolicy policy = policies.get(equipment.category());

        if (policy == null) {
            throw new IllegalStateException(
                    "No lending policy configured for category.");
        }

        policy.validate(days);

        Loan loan = Loan.request(studentId, equipmentId,
                days, Instant.now(clock));

        return saveAndNotify(loan);
    }

    // FR-02: Approve or reject
    public Loan approveLoan(String loanId) {
        Loan loan = getLoan(loanId);

        if (loan.status() != LoanStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending loans can be approved.");
        }

        boolean unavailable = loanRepository
                .findByEquipmentId(loan.equipmentId())
                .stream()
                .anyMatch(other ->
                        other.status() == LoanStatus.APPROVED
                        || other.status() == LoanStatus.CHECKED_OUT);

        if (unavailable) {
            throw new IllegalStateException(
                    "Equipment is already reserved or checked out.");
        }

        return saveAndNotify(loan.approve());
    }

    public Loan rejectLoan(String loanId) {
        return saveAndNotify(getLoan(loanId).reject());
    }

    // FR-03: Check out approved equipment
    public Loan checkOutLoan(String loanId) {
        return saveAndNotify(
                getLoan(loanId).checkOut(Instant.now(clock)));
    }

    // FR-04: Return checked-out equipment
    public Loan returnLoan(String loanId) {
        return saveAndNotify(
                getLoan(loanId).returnEquipment(Instant.now(clock)));
    }

    private Loan getLoan(String loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Loan not found."));
    }

    private Loan saveAndNotify(Loan loan) {
        loanRepository.save(loan);

        for (LoanListener listener : listeners) {
            try {
                listener.loanUpdated(loan);
            } catch (RuntimeException ignored) {
                // Listener failure must not undo a saved operation.
            }
        }

        return loan;
    }
}
