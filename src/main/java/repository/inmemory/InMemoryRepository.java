package repository.inmemory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

public abstract class InMemoryRepository<T> {

    protected final List<T> entities = new ArrayList<>();

    private final ToIntFunction<T> idExtractor;

    protected InMemoryRepository(ToIntFunction<T> idExtractor) {
        this.idExtractor = idExtractor;
    }

    public synchronized void save(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }

        int id = idExtractor.applyAsInt(entity);

        if (existsById(id)) {
            throw new IllegalArgumentException(
                "Entity with ID " + id + " already exists"
            );
        }

        entities.add(entity);
    }

    public synchronized void delete(int id) {
        boolean removed = entities.removeIf(
            entity -> idExtractor.applyAsInt(entity) == id
        );

        if (!removed) {
            throw new IllegalArgumentException(
                "Entity with ID " + id + " not found"
            );
        }
    }

    public synchronized boolean existsById(int id) {
        return entities.stream()
            .anyMatch(entity -> idExtractor.applyAsInt(entity) == id);
    }
}