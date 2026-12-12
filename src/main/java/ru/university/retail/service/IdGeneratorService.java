package ru.university.retail.service;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class IdGeneratorService {
    private final AtomicLong sequence = new AtomicLong();

    public long next() {
        long id = sequence.incrementAndGet();
        log.debug("Сгенерирован новый ID: {}", id);
        return id;
    }
}
