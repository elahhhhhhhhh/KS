package ru.university.retail.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ru.university.retail.model.Token;

public interface TokenRepository extends JpaRepository<Token, Long> {
}
