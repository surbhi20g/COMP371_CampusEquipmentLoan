package ca.ufv.comp371.repository;

import ca.ufv.comp371.domain.Loan;
import java.util.List;
import java.util.Optional;

public interface LoanRepository {
    void save(Loan loan);
    Optional<Loan> findById(String id);
    List<Loan> findAll();
    List<Loan> findByEquipmentId(String equipmentId);
}
