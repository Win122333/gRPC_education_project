package vk.chulkov.service;

import com.google.protobuf.ByteString;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import vk.chulkov.entity.KvEntity;
import vk.chulkov.exception.KvDeleteException;
import vk.chulkov.exception.KvNotFoundException;
import vk.chulkov.kv.grpc.*;
import vk.chulkov.repository.KvRepository;

import java.util.List;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class KvServiceImpl extends KvServiceGrpc.KvServiceImplBase {
    private final KvRepository repository;

    @Override
    public void put(
            PutRequest request,
            StreamObserver<PutResponse> responseObserver
    ) {
        String key = request.getKey();
        try {
            byte[] value = request.hasValue() ? request.getValue().toByteArray() : null;
            repository.save(key, value);
            responseObserver.onNext(PutResponse.newBuilder()
                    .setSuccess(true)
                    .build());
            responseObserver.onCompleted();

            log.info("Запрос PUT для ключа '{}' успешно обработан", key);
        } catch (Exception e) {
            log.error("Критическая ошибка при сохранении ключа '{}': {}", key, e.getMessage(), e);

            responseObserver.onError(Status.INTERNAL
                    .withDescription("Внутренняя ошибка сервера при сохранении в БД")
                    .asRuntimeException());
        }
    }

    @Override
    public void delete(
            DeleteRequest request,
            StreamObserver<DeleteResponse> responseObserver
    ) {
        String key = request.getKey();

        try {
            repository.delete(key);
            responseObserver.onNext(DeleteResponse.newBuilder()
                    .setSuccess(true)
                    .build());
            responseObserver.onCompleted();
        } catch (KvDeleteException e) {
            log.error("Ошибка при удалении несуществующего ключа {}: {}", request.getKey(), e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Критическая ошибка БД при удалении ключа {}: {}", key, e.getMessage(), e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Внутренняя ошибка сервера при обращении к БД")
                    .asRuntimeException());
        }
    }

    @Override
    public void range(
            RangeRequest request,
            StreamObserver<RangeResponse> responseObserver
    ) {
        String keyFrom = request.getKeySince();
        String keyTo = request.getKeyTo();
        log.info("Получен запрос RANGE от '{}' до '{}'", keyFrom, keyTo);

        try {
            List<KvEntity> result = repository.range(keyFrom, keyTo);

            result.forEach(x -> {
                RangeResponse.Builder response = RangeResponse.newBuilder()
                        .setKey(x.getKey());

                if (x.getValue() != null)
                    response.setValue(ByteString.copyFrom(x.getValue()));

                responseObserver.onNext(response.build());
            });

            responseObserver.onCompleted();
            log.info("Запрос RANGE успешно обработан, отправлено {} записей", result.size());
        } catch (Exception e) {
            log.error("Ошибка при выполнении RANGE: {}", e.getMessage(), e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Внутренняя ошибка сервера")
                    .asRuntimeException());
        }
    }

    @Override
    public void count(
            CountRequest request,
            StreamObserver<CountResponse> responseObserver
    ) {
        log.info("Получен запрос COUNT");
        try {
            Long result = repository.count();

            responseObserver.onNext(CountResponse.newBuilder()
                    .setCount(result)
                    .build());
            responseObserver.onCompleted();

            log.info("Запрос COUNT успешно обработан. Результат: {}", result);
        } catch (Exception e) {
            log.error("Ошибка при подсчете количества записей: {}", e.getMessage(), e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Внутренняя ошибка сервера")
                    .asRuntimeException());
        }
    }

    @Override
    public void get(
            GetRequest request,
            StreamObserver<GetResponse> responseObserver
    ) {
        String key = request.getKey();
        log.info("Получен запрос GET для ключа: '{}'", key);
        try {
            KvEntity entity = repository.getByKey(key);

            GetResponse.Builder response = GetResponse.newBuilder()
                    .setKey(entity.getKey());
            if (entity.getValue() != null) {
                response.setValue(ByteString.copyFrom(entity.getValue()));
            }

            responseObserver.onNext(response.build());
            responseObserver.onCompleted();
            log.info("Запрос GET для ключа '{}' успешно обработан", key);

        } catch (KvNotFoundException e) {
            log.warn("GET: {}", e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("Критическая ошибка при GET запросе ключа '{}': {}", key, e.getMessage(), e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription("Внутренняя ошибка сервера")
                    .asRuntimeException());
        }

    }
}
