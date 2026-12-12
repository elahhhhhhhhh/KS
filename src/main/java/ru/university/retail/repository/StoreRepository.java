package ru.university.retail.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.retail.model.Store;

public interface StoreRepository extends JpaRepository<Store, Long> {

}
