package com.example.medicinedemo.controller;

import com.example.medicinedemo.entity.Medicine;
import com.example.medicinedemo.service.MedicineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
@Slf4j
public class MedicineController {

    private final MedicineService medicineService;

    @GetMapping("/{id}")
    public ResponseEntity<Medicine> getMedicine(@PathVariable Long id) {
        long startTime = System.currentTimeMillis();

        Optional<Medicine> medicine = medicineService.getMedicineById(id);

        long endTime = System.currentTimeMillis();
        long responseTime = endTime - startTime;

        log.info("⏱️ Response time: {} ms", responseTime);

        if (medicine.isPresent()) {
            log.info("📦 Returning medicine: ID={}, Name={}, Price={}, Stock={}",
                    medicine.get().getId(),
                    medicine.get().getName(),
                    medicine.get().getPrice(),
                    medicine.get().getQuantityInStock());
            return ResponseEntity.ok(medicine.get());
        } else {
            log.warn("❌ Medicine not found with ID: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/import")
    public ResponseEntity<Medicine> importMedicine(
            @PathVariable Long id,
            @RequestParam int quantity) {

        log.info("📦 IMPORT REQUEST - ID: {}, Quantity: {}", id, quantity);

        try {
            Medicine updated = medicineService.importMedicine(id, quantity);
            log.info("✅ Import successful! New stock: {}", updated.getQuantityInStock());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("❌ Import failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/export")
    public ResponseEntity<Medicine> exportMedicine(
            @PathVariable Long id,
            @RequestParam int quantity) {

        log.info("📤 EXPORT REQUEST - ID: {}, Quantity: {}", id, quantity);

        try {
            Medicine updated = medicineService.exportMedicine(id, quantity);
            log.info("✅ Export successful! New stock: {}", updated.getQuantityInStock());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("❌ Export failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    public ResponseEntity<Medicine> createMedicine(@RequestBody Medicine medicine) {
        log.info("➕ CREATE NEW MEDICINE: {}", medicine.getName());
        Medicine created = medicineService.createMedicine(medicine);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicine> updateMedicine(
            @PathVariable Long id,
            @RequestBody Medicine medicineRequest) {

        medicineRequest.setId(id);
        try {
            Medicine updated = medicineService.updateMedicine(medicineRequest);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
        return ResponseEntity.noContent().build();
    }
}