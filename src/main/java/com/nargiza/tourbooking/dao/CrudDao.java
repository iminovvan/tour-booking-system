package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.exception.DaoException;

import java.util.List;
import java.util.Optional;

public interface CrudDao<T, ID> {
    /**
     * Finds an entity by its identifier.
     *
     * @param id identifier of the entity to find
     * @return an {@link Optional} containing the found entity or an empty {@link Optional} if no entity exists
     * with the specified identifier
     * @throws DaoException if a data access error occurs
     */
    Optional<T> findById(ID id);

    /**
     * Retrieves all entities.
     *
     * @return a list of all entities
     * @throws DaoException if a data access error occurs
     */
    List<T> findAll();

    /**
     * Saves a new entity.
     *
     * @param entity entity to save
     * @return the saved entity
     * @throws DaoException if the entity cannot be saved
     */
    T save(T entity);

    /**
     * Updates an existing entity.
     *
     * @param entity entity to update
     * @return the updated entity
     * @throws DaoException if the entity cannot be updated
     */
    T update(T entity);

    /**
     * Deletes an entity by its identifier.
     *
     * @param id identifier of the entity to delete
     * @throws DaoException if the entity cannot be deleted
     */
    void deleteById(ID id);
}
