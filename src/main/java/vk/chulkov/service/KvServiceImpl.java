package vk.chulkov.service;

import io.grpc.stub.StreamObserver;
import io.tarantool.client.crud.Condition;
import io.tarantool.client.crud.TarantoolCrudClient;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Value;
import vk.chulkov.kv.grpc.*;

import java.util.Arrays;
import java.util.List;

@GrpcService
@RequiredArgsConstructor
public class KvServiceImpl extends KvServiceGrpc.KvServiceImplBase {

    private final TarantoolCrudClient tarantoolClient;

    @Value("${tarantool.space:KV}") private String space;

    @Override
    public void put(
            PutRequest request,
            StreamObserver<PutResponse> responseObserver
    ) {
        String key = request.getKey();
        byte[] arr = request.hasValue() ? request.getValue().toByteArray() : null;
        List<Object> row = Arrays.asList(key, arr);

        tarantoolClient.space(space)
                .replace(row)
                .join();

        responseObserver.onNext(PutResponse.newBuilder()
                        .setSuccess(true)
                .build());
        responseObserver.onCompleted();
    }

    @Override
    public void delete(
            DeleteRequest request,
            StreamObserver<DeleteResponse> responseObserver
    ) {
        String key = request.getKey();

//        tarantoolClient.space(space)
//                .delete()
//                .join();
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

        var entity = tarantoolClient.space(space)
                .get(key)
                .join();
//        responseObserver.onNext(GetResponse.newBuilder()
//                        .setKey(entity.get)
//                .build()).onCompleted();
    }
}
