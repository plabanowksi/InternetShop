package repository.inmemory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.ToIntFunction;

public abstract class InMemoryRepository<T> {

    protected final List<T> entities = new ArrayList<>();

    private final ToIntFunction<T> idExtractor;

    protected InMemoryRepository(ToIntFunction<T> idExtractor) {
        this.idExtractor = idExtractor;
    }

    public void save(T entity) {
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

    public void update(int id, T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }

        if (idExtractor.applyAsInt(entity) != id) {
            throw new IllegalArgumentException("Entity IDs do not match");
        }

        for (int i = 0; i < entities.size(); i++) {
            if (idExtractor.applyAsInt(entities.get(i)) == id) {
                entities.set(i, entity);
                return;
            }
        }

        throw new IllegalArgumentException(
            "Entity with ID " + id + " not found"
        );
    }

    public void delete(int id) {
        boolean removed = entities.removeIf(
            entity -> idExtractor.applyAsInt(entity) == id
        );

        if (!removed) {
            throw new IllegalArgumentException(
                "Entity with ID " + id + " not found"
            );
        }
    }

    public List<T> findAll() {
        return new ArrayList<>(entities);
    }

    public Optional<T> findById(int id) {
        return entities.stream()
            .filter(entity -> idExtractor.applyAsInt(entity) == id)
            .findFirst();
    }

    public boolean existsById(int id) {
        return entities.stream()
            .anyMatch(entity -> idExtractor.applyAsInt(entity) == id);
    }
}