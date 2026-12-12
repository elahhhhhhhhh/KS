package ru.university.retail.scheduler;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.dto.ReportRequestedEvent;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.scheduler.enabled", havingValue = "true")
public class ReportScheduler {

    private final ApplicationEventPublisher eventPublisher;

    @Scheduled(fixedRate = 5000) // 5 секунд
    public void scheduleReportGeneration() {
        String reportId = UUID.randomUUID().toString();
        log.info("[Поток : {}] Инициирована генерация отчета {}",
                Thread.currentThread().getName(),
                reportId);

        eventPublisher.publishEvent(new ReportRequestedEvent(reportId, LocalDateTime.now()));
    }
}
