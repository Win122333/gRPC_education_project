package vk.chulkov.exception;

public class KvNotFoundException extends RuntimeException {
    public KvNotFoundException(String message) {
        super(message);
    }
}
