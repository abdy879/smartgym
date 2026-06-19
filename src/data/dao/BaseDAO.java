package data.dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Base Data Access Object interface.
 * Defines common CRUD operations for all entities.
 * 
 * @author MuscleForge Team
 * @version 1.0
 * @param <T> the type of entity
 * @param <ID> the type of entity ID
 */
public interface BaseDAO<T, ID> {
    
    /**
     * Creates a new entity in the database
     * 
     * @param entity the entity to create
     * @return the created entity with generated ID
     * @throws SQLException if database error occurs
     */
    T create(T entity) throws SQLException;
    
    /**
     * Retrieves an entity by its ID
     * 
     * @param id the entity ID
     * @return the entity, or null if not found
     * @throws SQLException if database error occurs
     */
    T findById(ID id) throws SQLException;
    
    /**
     * Retrieves all entities
     * 
     * @return list of all entities
     * @throws SQLException if database error occurs
     */
    List<T> findAll() throws SQLException;
    
    /**
     * Updates an existing entity
     * 
     * @param entity the entity to update
     * @return the updated entity
     * @throws SQLException if database error occurs
     */
    T update(T entity) throws SQLException;
    
    /**
     * Deletes an entity by its ID
     * 
     * @param id the entity ID
     * @return true if deleted, false if not found
     * @throws SQLException if database error occurs
     */
    boolean delete(ID id) throws SQLException;
    
    /**
     * Checks if an entity exists by its ID
     * 
     * @param id the entity ID
     * @return true if exists, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean exists(ID id) throws SQLException;
    
    /**
     * Counts the total number of entities
     * 
     * @return the total count
     * @throws SQLException if database error occurs
     */
    int count() throws SQLException;
}
