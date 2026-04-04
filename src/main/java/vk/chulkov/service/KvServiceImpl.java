package vk.chulkov.service;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import vk.chulkov.entity.KvEntity;
import vk.chulkov.exception.KvDeleteException;
import vk.chulkov.kv.grpc.*;
import vk.chulkov.repository.KvRepository;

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
        }
        catch (KvDeleteException e) {
            log.error("Ошибка при удалении несуществующего ключа {}: {}", request.getKey(), e.getMessage());
            responseObserver.onError(Status.NOT_FOUND
                            .withDescription(e.getMessage())
                            .asRuntimeException());
        }
        catch (Exception e) {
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

    }

    @Override
    public void count(
            CountRequest request,
            StreamObserver<CountResponse> responseObserver
    ) {
//        request.
    }

    @Override
    public void get(
            GetRequest request,
            StreamObserver<GetResponse> responseObserver
    ) {
        String key = request.getKey();

        KvEntity entity = repository.getByKey(key);

        responseObserver.onNext(GetResponse.newBuilder()
                        .setKey(entity.getKey())
                        .setValue()
                .build());
//        responseObserver.onNext(GetResponse.newBuilder()
//                        .setKey(entity.get)
//                .build()).onCompleted();
    }
}
