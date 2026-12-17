package com.sharebite.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic DAO interface demonstrating Java Generics (<T, ID>) across all DAOs.
 *
 * @param <T>  Entity type
 * @param <ID> Primary key type
 */
public interface CrudDao<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean update(T entity);
    boolean delete(ID id);
}
