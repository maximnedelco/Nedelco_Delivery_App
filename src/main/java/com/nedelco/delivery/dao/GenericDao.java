package com.nedelco.delivery.dao;

import java.util.List;
import java.util.Optional;

/**
 * Interfață generică DAO (Data Access Object).
 * Demonstrează utilizarea INTERFEȚEI și GENERICELOR.
 *
 * @param <T>  Tipul entității
 * @param <ID> Tipul identificatorului
 */
public interface GenericDao<T, ID> {

    /** Salvează o entitate nouă și returnează ID-ul generat. */
    int save(T entity) throws Exception;

    /** Actualizează o entitate existentă. */
    boolean update(T entity) throws Exception;

    /** Șterge o entitate după ID. */
    boolean delete(ID id) throws Exception;

    /** Găsește o entitate după ID. */
    Optional<T> findById(ID id) throws Exception;

    /** Returnează toate entitățile. */
    List<T> findAll() throws Exception;
}
