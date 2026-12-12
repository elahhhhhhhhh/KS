package ru.university.retail.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.exception.ResourceNotFoundException;
import ru.university.retail.model.Supplier;
import ru.university.retail.repository.SupplierRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class SupplierService {
    private final SupplierRepository repository;

    public List<Supplier> getAll() {
        log.info("Получение списка всех поставщиков");
        return repository.findAll();
    }

    public Supplier getById(Long id) {
        log.info("Получение поставщика id={}", id);
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found: " + id));
    }

    public Supplier create(Supplier supplier) {
        log.info("Создание поставщика: {}", supplier.getName());
        supplier.setId(null);
        return repository.save(supplier);
    }

    public Supplier update(Long id, Supplier updated) {
        log.info("Обновление поставщика id={}", id);
        Supplier existing = getById(id);
        existing.setName(updated.getName());
        existing.setContactInfo(updated.getContactInfo());
        return repository.save(existing);
    }

    public void delete(Long id) {
        log.info("Удаление поставщика id={}", id);
        Supplier existing = getById(id);
        repository.delete(existing);
    }
}
