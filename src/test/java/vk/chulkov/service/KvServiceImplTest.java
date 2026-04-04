package vk.chulkov.service;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import vk.chulkov.entity.KvEntity;
import vk.chulkov.exception.KvNotFoundException;
import vk.chulkov.kv.grpc.*;
import vk.chulkov.repository.KvRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KvServiceImplTest {

    @Mock
    private KvRepository repository;

    @Mock
    private StreamObserver<PutResponse> putResponseObserver;
    @Mock
    private StreamObserver<GetResponse> getResponseObserver;
    @Mock
    private StreamObserver<RangeResponse> rangeResponseObserver;

    @InjectMocks
    private KvServiceImpl kvService;

    private final String TEST_KEY = "user_1";
    private final byte[] TEST_VALUE = "hello".getBytes();

    @Test
    @DisplayName("PUT: Успешное сохранение данных")
    void put_Success() {
        // Arrange
        PutRequest request = PutRequest.newBuilder()
                .setKey(TEST_KEY)
                .setValue(com.google.protobuf.ByteString.copyFrom(TEST_VALUE))
                .build();

        // Act
        kvService.put(request, putResponseObserver);

        // Assert
        verify(repository).save(eq(TEST_KEY), any(byte[].class));

        ArgumentCaptor<PutResponse> captor = ArgumentCaptor.forClass(PutResponse.class);
        verify(putResponseObserver).onNext(captor.capture());
        assertTrue(captor.getValue().getSuccess());
        verify(putResponseObserver).onCompleted();
    }

    @Test
    @DisplayName("GET: Успешное получение существующего ключа")
    void get_Success() {
        // Arrange
        KvEntity entity = KvEntity.builder()
                .key(TEST_KEY)
                .value(TEST_VALUE)
                .build();
        when(repository.getByKey(TEST_KEY)).thenReturn(entity);

        GetRequest request = GetRequest.newBuilder().setKey(TEST_KEY).build();

        // Act
        kvService.get(request, getResponseObserver);

        // Assert
        ArgumentCaptor<GetResponse> captor = ArgumentCaptor.forClass(GetResponse.class);
        verify(getResponseObserver).onNext(captor.capture());

        assertEquals(TEST_KEY, captor.getValue().getKey());
        assertArrayEquals(TEST_VALUE, captor.getValue().getValue().toByteArray());
        verify(getResponseObserver).onCompleted();
    }

    @Test
    @DisplayName("GET: Возврат ошибки NOT_FOUND, если ключа нет")
    void get_NotFound() {
        // Arrange
        when(repository.getByKey(TEST_KEY)).thenThrow(new KvNotFoundException("Not found"));
        GetRequest request = GetRequest.newBuilder().setKey(TEST_KEY).build();

        // Act
        kvService.get(request, getResponseObserver);

        // Assert
        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(getResponseObserver).onError(captor.capture());

        StatusRuntimeException exception = (StatusRuntimeException) captor.getValue();
        assertEquals(Status.Code.NOT_FOUND, exception.getStatus().getCode());
    }

    @Test
    @DisplayName("RANGE: Отправка нескольких объектов через onNext")
    void range_Success() {
        // Arrange
        List<KvEntity> mockList = List.of(
                new KvEntity("k1", "v1".getBytes()),
                new KvEntity("k2", "v2".getBytes())
        );
        when(repository.range("a", "z")).thenReturn(mockList);

        RangeRequest request = RangeRequest.newBuilder()
                .setKeySince("a")
                .setKeyTo("z")
                .build();

        // Act
        kvService.range(request, rangeResponseObserver);

        // Assert
        // Проверяем, что onNext вызвался ровно 2 раза (по количеству элементов)
        verify(rangeResponseObserver, times(2)).onNext(any(RangeResponse.class));
        verify(rangeResponseObserver).onCompleted();
    }

    @Test
    @DisplayName("COUNT: Успешный подсчет записей")
    void count_Success() {
        // Arrange
        StreamObserver<CountResponse> countObserver = mock(StreamObserver.class);
        when(repository.count()).thenReturn(500L);

        // Act
        kvService.count(CountRequest.newBuilder().build(), countObserver);

        // Assert
        ArgumentCaptor<CountResponse> captor = ArgumentCaptor.forClass(CountResponse.class);
        verify(countObserver).onNext(captor.capture());
        assertEquals(500L, captor.getValue().getCount());
        verify(countObserver).onCompleted();
    }
}