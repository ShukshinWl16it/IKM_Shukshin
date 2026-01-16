package com.furniture.ikm.repository;

import com.furniture.ikm.entity.Furniture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для работы с сущностью {@link Furniture}.
 * <p>
 * Этот интерфейс расширяет {@link JpaRepository}, предоставляя стандартные
 * операции CRUD (Create, Read, Update, Delete) для работы с мебелью
 * в базе данных. Spring Data JPA автоматически реализует этот интерфейс.
 * </p>
 * <p>
 * Интерфейс также определяет специализированные методы для поиска мебели
 * по различным критериям и пользовательские запросы с использованием
 * аннотации {@link Query}.
 * </p>
 */
@Repository
public interface FurnitureRepository extends JpaRepository<Furniture, Long> {

    /**
     * Находит мебель, название которой содержит указанную строку, игнорируя регистр.
     *
     * @param name строка для поиска в названии мебели
     * @return список мебели, название которой содержит указанную строку
     */
    List<Furniture> findByNameContainingIgnoreCase(String name);

    /**
     * Находит мебель, название компании-производителя которой содержит указанную строку, игнорируя регистр.
     *
     * @param company строка для поиска в названии компании
     * @return список мебели, компания-производитель которой содержит указанную строку
     */
    List<Furniture> findByCompanyContainingIgnoreCase(String company);

    /**
     * Находит мебель, цвет которой содержит указанную строку, игнорируя регистр.
     *
     * @param color строка для поиска в названии цвета
     * @return список мебели, цвет которой содержит указанную строку
     */
    List<Furniture> findByColorContainingIgnoreCase(String color);

    /**
     * Находит мебель, принадлежащую указанной категории.
     *
     * @param categoryId идентификатор категории
     * @return список мебели, принадлежащей указанной категории
     */
    List<Furniture> findByCategoryId(Long categoryId);
    /**
     * Находит всю мебель с загруженными связанными сущностями (категориями и поставщиками).
     * <p>
     * Использует JPQL запрос с JOIN FETCH для оптимизации загрузки связанных данных
     * и предотвращения проблемы N+1 запросов.
     * </p>
     *
     * @return список всей мебели с загруженными категориями и поставщиками
     */
    @Query("SELECT f FROM Furniture f LEFT JOIN FETCH f.category LEFT JOIN FETCH f.suppliers")
    List<Furniture> findAllWithRelations();
}