package lab2.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;


public interface Dao<T> {

    void add(T item) throws SQLException;

    Optional<T> findById(int id) throws SQLException;

    List<T> findAll() throws SQLException;

    boolean update(T item) throws SQLException;

    boolean delete(int id) throws SQLException;
}
