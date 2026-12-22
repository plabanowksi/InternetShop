package repository.inmemory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Generic base class for in-memory repositories.
 * Provides common operations for storing, deleting and checking
 * entities using their unique identifiers.
 *
 * @param <T> type of entities stored in the repository
 */
public abstract class InMemoryRepository<T> {

    protected final List<T> entities = new ArrayList<>();

    private final ToIntFunction<T> idExtractor;

    /**
     * Creates a repository with a function used to extract
     * the unique identifier from an entity.
     *
     * @param idExtractor function that extracts an entity's ID
     */
    protected InMemoryRepository(ToIntFunction<T> idExtractor) {
        this.idExtractor = idExtractor;
    }

    /**
     * Saves an entity in the repository.
     *
     * @param entity entity to save
     * @throws IllegalArgumentException if the entity is null
     *         or an entity with the same ID already exists
     */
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

    /**
     * Deletes an entity with the specified identifier.
     *
     * @param id unique identifier of the entity to delete
     * @throws IllegalArgumentException if no entity with the
     *         specified ID exists
     */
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

    /**
     * Checks whether an entity with the specified identifier exists.
     *
     * @param id unique identifier to check
     * @return true if an entity with the specified ID exists,
     *         false otherwise
     */
    public synchronized boolean existsById(int id) {
        return entities.stream()
            .anyMatch(entity -> idExtractor.applyAsInt(entity) == id);
    }
}