package vk.chulkov.generator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import vk.chulkov.repository.KvRepository;

import java.nio.charset.StandardCharsets;
import java.util.stream.IntStream;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.generate-data", havingValue = "true")
public class DataGenerator implements CommandLineRunner {

    private final KvRepository repository;

    @Override
    public void run(String... args) {
        long startTime = System.currentTimeMillis();

        IntStream.rangeClosed(1, 5_000_000).parallel().forEach(i -> {

            String key = String.format("user_%07d", i);
            byte[] value = "test_data".getBytes(StandardCharsets.UTF_8);

            repository.save(key, value);

            if (i % 100_000 == 0) {
                log.info("Сгенерировано {} записей...", i);
            }
        });

        long endTime = System.currentTimeMillis();
        log.info("Генерация успешно завершена! Заняло: {} секунд", (endTime - startTime) / 1000);
    }
}