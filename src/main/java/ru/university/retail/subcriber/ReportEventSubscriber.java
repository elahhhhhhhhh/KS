package ru.university.retail.subcriber;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.config.StorageProperties;
import ru.university.retail.dto.ReportComplitedEvent;
import ru.university.retail.dto.ReportRequestedEvent;
import ru.university.retail.repository.ProductRepository;
import ru.university.retail.repository.SaleRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReportEventSubscriber {
    private final ApplicationEventPublisher eventPublisher;
    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final StorageProperties storageProperties;

    @Async("taskExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleReportRequested(ReportRequestedEvent event) {
        log.info("[Поток : {}] Начата генерация отчета {} от {}",
                Thread.currentThread().getName(),
                event.reportId(),
                event.requestedAt());

        try {
            long totalSales = saleRepository.count();
            long totalProducts = productRepository.count();
            String reportContent = String.format(
                    "Отчет: %s%nВремя запроса: %s%nВсего товаров в каталоге: %d%nВсего продаж: %d%n",
                    event.reportId(), event.requestedAt(), totalProducts, totalSales);

            Path reportsDir = Path.of(storageProperties.getRootDir(), "reports");
            Files.createDirectories(reportsDir);
            Files.writeString(reportsDir.resolve("report-" + event.reportId() + ".txt"), reportContent);
        } catch (Exception e) {
            log.error("Ошибка при генерации отчета {}: {}", event.reportId(), e.getMessage());
        }
        log.info("[Поток : {}] Выполнена генерация отчета {}",
                Thread.currentThread().getName(),
                event.reportId());
        eventPublisher.publishEvent(new ReportComplitedEvent(event.reportId(), "COMPLETED"));
    }
}
