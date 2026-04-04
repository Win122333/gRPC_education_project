package vk.chulkov.repository;

import io.tarantool.client.box.TarantoolBoxClient;
import io.tarantool.client.box.TarantoolBoxSpace;
import io.tarantool.client.box.options.SelectOptions;
import io.tarantool.core.protocol.BoxIterator;
import io.tarantool.mapping.Tuple;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import vk.chulkov.entity.KvEntity;
import vk.chulkov.exception.KvDeleteException;
import vk.chulkov.exception.KvNotFoundException;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Repository
@RequiredArgsConstructor
public class KvRepository {
    private final TarantoolBoxClient client;
    private final TarantoolBoxSpace space;

    public void save(String key, byte[] value) {
        int valueSize = (value != null) ? value.length : 0;
        log.debug("Сохранение записи в Tarantool. Ключ: '{}', Размер значения: {} байт", key, valueSize);

        space.replace(KvEntity.builder()
                        .key(key)
                        .value(value)
                        .build())
                .join();

        log.debug("Запись с ключом '{}' успешно сохранена", key);
    }

    public List<KvEntity> getAll() {
        log.debug("Запрос на получение всех записей (лимит 10)");

        List<KvEntity> result = space.select(
                        Arrays.asList(),
                        SelectOptions.builder()
                                .withLimit(10)
                                .build(),
                        KvEntity.class
                ).join().get().stream()
                .map(Tuple::get)
                .toList();

        log.debug("Получено {} записей", result.size());
        return result;
    }

    public KvEntity getByKey(String key) {
        log.debug("Поиск записи по ключу: '{}'", key);

        List<Tuple<KvEntity>> result = space.select(
                Arrays.asList(key),
                SelectOptions.builder().build(),
                KvEntity.class
        ).join().get();

        if (result.isEmpty()) {
            log.warn("Запись с ключом '{}' не найдена в БД", key);
            throw new KvNotFoundException("Сущность не найдена с данным ключом " + key);
        }

        log.debug("Запись с ключом '{}' успешно найдена", key);
        return result.get(0).get();
    }

    public void delete(String key) {
        log.debug("Удаление записи по ключу: '{}'", key);
        var result = space.delete(Arrays.asList(key)).join().get();
        if (result.isEmpty())
            throw new KvDeleteException("Не удалось удалить по ключу " + key);
        log.debug("Операция удаления для ключа '{}' завершена", key);
    }

    public List<KvEntity> range(String keyFrom, String keyTo) {
        log.info("Запрос диапазона ключей от '{}' до '{}'", keyFrom, keyTo);

        List<KvEntity> result = space.select(
                        Arrays.asList(keyFrom),
                        SelectOptions.builder()
                                .withIterator(BoxIterator.GE)
                                .withLimit(1000)
                                .build(),
                        KvEntity.class
                ).join().get().stream()
                .map(Tuple::get)
                .filter(x -> x.getKey().compareTo(keyTo) <= 0)
                .toList();

        log.info("Найдено {} записей в заданном диапазоне", result.size());
        return result;
    }

    public Long count() {
        log.debug("Запрос на подсчет общего количества записей в спейсе");
        List<?> result = client.eval("return box.space.KV:count()").join().get();

        if (result != null && !result.isEmpty()) {
            Long count = ((Number) result.get(0)).longValue();
            log.debug("Общее количество записей: {}", count);
            return count;
        }

        log.warn("Не удалось получить количество записей, возвращаем 0");
        return 0L;
    }
}