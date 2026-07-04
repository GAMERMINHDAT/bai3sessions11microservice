package com.example.medicinedemo.service;

import com.example.medicinedemo.entity.Medicine;
import com.example.medicinedemo.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final AlertPublisherService alertPublisherService;

    @Cacheable(value = "medicines", key = "#id")
    public Optional<Medicine> getMedicineById(Long id) {
        log.info("🔍 === FETCHING FROM DATABASE - Medicine ID: {} ===", id);
        return medicineRepository.findById(id);
    }

    @Transactional
    public Medicine importMedicine(Long id, int quantity) {
        log.info("📦 === IMPORTING MEDICINE - ID: {}, Quantity: {} ===", id, quantity);

        Optional<Medicine> optionalMedicine = medicineRepository.findById(id);
        if (optionalMedicine.isEmpty()) {
            throw new RuntimeException("Medicine not found with id: " + id);
        }

        Medicine medicine = optionalMedicine.get();
        int oldQuantity = medicine.getQuantityInStock();
        medicine.setQuantityInStock(oldQuantity + quantity);

        Medicine updatedMedicine = medicineRepository.save(medicine);

        // Gửi alert
        String message = String.format("Đã nhập %d hộp %s", quantity, medicine.getName());
        alertPublisherService.sendAlert("IMPORT", message);

        log.info("✅ Imported {} units of medicine ID: {}", quantity, id);

        // Xóa cache
        clearCache(id);

        return updatedMedicine;
    }

    @Transactional
    public Medicine exportMedicine(Long id, int quantity) {
        log.info("📤 === EXPORTING MEDICINE - ID: {}, Quantity: {} ===", id, quantity);

        Optional<Medicine> optionalMedicine = medicineRepository.findById(id);
        if (optionalMedicine.isEmpty()) {
            throw new RuntimeException("Medicine not found with id: " + id);
        }

        Medicine medicine = optionalMedicine.get();
        int oldQuantity = medicine.getQuantityInStock();

        if (oldQuantity < quantity) {
            throw new RuntimeException("Insufficient stock! Available: " + oldQuantity);
        }

        medicine.setQuantityInStock(oldQuantity - quantity);
        Medicine updatedMedicine = medicineRepository.save(medicine);

        // Gửi alert
        String message = String.format("Đã xuất %d hộp %s", quantity, medicine.getName());
        alertPublisherService.sendAlert("EXPORT", message);

        log.info("✅ Exported {} units of medicine ID: {}", quantity, id);

        // Xóa cache
        clearCache(id);

        return updatedMedicine;
    }

    @CacheEvict(value = "medicines", key = "#medicine.id")
    @Transactional
    public Medicine updateMedicine(Medicine medicine) {
        log.info("🔄 === UPDATING MEDICINE - ID: {} ===", medicine.getId());

        if (!medicineRepository.existsById(medicine.getId())) {
            throw new RuntimeException("Medicine not found with id: " + medicine.getId());
        }

        Medicine updatedMedicine = medicineRepository.save(medicine);
        log.info("✅ Cache for medicine ID {} has been evicted!", medicine.getId());
        return updatedMedicine;
    }

    @CacheEvict(value = "medicines", key = "#id")
    @Transactional
    public void deleteMedicine(Long id) {
        log.info("🗑️ === DELETING MEDICINE - ID: {} ===", id);
        medicineRepository.deleteById(id);
        log.info("✅ Cache for medicine ID {} has been evicted!", id);
    }

    @CacheEvict(value = "medicines", key = "#id")
    public void clearCache(Long id) {
        log.info("🗑️ Cache cleared for medicine ID: {}", id);
    }

    public Medicine createMedicine(Medicine medicine) {
        log.info("➕ === CREATING NEW MEDICINE: {} ===", medicine.getName());
        Medicine saved = medicineRepository.save(medicine);

        // Gửi alert
        String message = String.format("Đã thêm mới thuốc: %s (Số lượng: %d)",
                medicine.getName(), medicine.getQuantityInStock());
        alertPublisherService.sendAlert("INFO", message);

        return saved;
    }

    @CacheEvict(value = "medicines", allEntries = true)
    public void clearAllCache() {
        log.info("🗑️ === CLEARING ALL MEDICINES CACHE ===");
    }
}