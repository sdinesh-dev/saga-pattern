package org.dinesh.inventory;

import org.springframework.data.repository.CrudRepository;

public interface InventoryRepository extends CrudRepository<InventoryEntity, Long> {
    Iterable<InventoryEntity> findByItem(String item);
}
