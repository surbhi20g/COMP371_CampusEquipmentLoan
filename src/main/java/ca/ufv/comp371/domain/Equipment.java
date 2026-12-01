package ca.ufv.comp371.domain;

public record Equipment(
        String equipmentId,
        String name,
        EquipmentCategory category) {

    public Equipment {
        if (equipmentId == null || equipmentId.isBlank()) {
            throw new IllegalArgumentException("Equipment ID is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Equipment name is required.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Equipment category is required.");
        }
    }
}
