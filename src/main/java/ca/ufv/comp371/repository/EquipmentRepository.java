package ca.ufv.comp371.repository;

import ca.ufv.comp371.domain.Equipment;
import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {
    void save(Equipment equipment);
    Optional<Equipment> findById(String id);
    List<Equipment> findAll();
}
