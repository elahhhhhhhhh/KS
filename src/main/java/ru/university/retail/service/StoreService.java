package ru.university.retail.service;

import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.exception.ResourceNotFoundException;
import ru.university.retail.model.Store;
import ru.university.retail.repository.StoreRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoreService {
    private final StoreRepository repository;

    public List<Store> getAll() {
        log.info("Получение списка всех магазинов");
        return repository.findAll();
    }

    public Store getById(Long id) {
        log.info("Получение магазина id={}", id);
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found: " + id));
    }

    public Store create(Store store) {
        log.info("Создание магазина: {}", store.getAddress());
        store.setId(null);
        return repository.save(store);
    }

    public Store update(Long id, Store updated) {
        log.info("Обновление магазина id={}", id);
        Store existing = getById(id);
        existing.setAddress(updated.getAddress());
        return repository.save(existing);
    }

    public void delete(Long id) {
        log.info("Удаление магазина id={}", id);
        Store existing = getById(id);
        repository.delete(existing);
    }
}
