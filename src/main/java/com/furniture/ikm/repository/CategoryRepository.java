package com.furniture.ikm.repository;

import com.furniture.ikm.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Репозиторий для работы с категориями в базе данных.
 * <p>
 * Обеспечивает доступ к данным категорий через Spring Data JPA.
 * Содержит как стандартные CRUD операции, так и специализированные
 * методы для поиска категорий по различным критериям.
 * </p>
 * <p>
 * <strong>Особенности:</strong>
 * <ul>
 *   <li>Метод поиска по имени с игнорированием регистра - для удобства пользователей</li>
 *   <li>Проверка существования категории по имени - для валидации уникальности</li>
 *   <li>Интеграция с Spring Data - автоматическая реализация базовых операций</li>
 * </ul>
 * </p>
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Поиск категорий по частичному совпадению имени.
     * <p>
     * Используется в функциях поиска и автодополнения.
     * Нечувствителен к регистру для удобства пользователей.
     * </p>
     *
     * @param name часть названия категории для поиска
     * @return список категорий, содержащих указанную строку в названии
     */
    List<Category> findByNameContainingIgnoreCase(String name);

    /**
     * Проверка существования категории с указанным именем.
     * <p>
     * Критически важен для обеспечения уникальности названий категорий.
     * Используется перед созданием новой категории.
     * </p>
     *
     * @param name проверяемое название категории
     * @return true если категория с таким именем уже существует
     */
    boolean existsByName(String name);
}