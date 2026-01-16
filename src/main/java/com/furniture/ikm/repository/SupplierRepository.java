package com.furniture.ikm.repository;

import com.furniture.ikm.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Репозиторий для работы с сущностью {@link Supplier}.
 * <p>
 * Этот интерфейс расширяет {@link JpaRepository}, предоставляя стандартные
 * операции CRUD (Create, Read, Update, Delete) для работы с поставщиками
 * в базе данных. Spring Data JPA автоматически реализует этот интерфейс.
 * </p>
 * <p>
 * Интерфейс также определяет специализированные методы для поиска поставщиков
 * по различным критериям и пользовательские запросы с использованием
 * аннотации {@link Query}.
 * </p>
 */
@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

    /**
     * Находит поставщиков, название которых содержит указанную строку, игнорируя регистр.
     *
     * @param name строка для поиска в названии поставщика
     * @return список поставщиков, название которых содержит указанную строку
     */
    List<Supplier> findBySupplierNameContainingIgnoreCase(String name);

    /**
     * Находит поставщиков, связанных с мебелью, название которой содержит указанную строку, игнорируя регистр.
     * <p>
     * Использует JPQL запрос для поиска поставщиков по названию связанной мебели.
     * Метод полезен для поиска всех поставщиков конкретного товара.
     * </p>
     *
     * @param furnitureName строка для поиска в названии мебели
     * @return список поставщиков, связанных с мебелью, название которой содержит указанную строку
     */
    @Query("SELECT s FROM Supplier s WHERE LOWER(s.furniture.name) LIKE LOWER(CONCAT('%', :furnitureName, '%'))")
    List<Supplier> findByFurnitureNameContainingIgnoreCase(@Param("furnitureName") String furnitureName);
}