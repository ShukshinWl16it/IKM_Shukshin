package com.furniture.ikm.service;

import com.furniture.ikm.entity.Category;
import com.furniture.ikm.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Сервис для работы с категориями мебели.
 * <p>
 * Этот класс инкапсулирует логику, связанную с операциями над категориями.
 * Сервис использует репозиторий {@link CategoryRepository} для доступа к данным
 * и добавляет дополнительную логику, такую как проверки и обработку исключений.
 * </p>
 * <p>
 * Все методы сервиса выполняются в транзакционном контексте благодаря аннотации
 * {@link Transactional}, что обеспечивает целостность данных.
 * </p>
 */
@Service
@Transactional
public class CategoryService {
    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Получает все категории из базы данных.
     * <p>
     * Передает вызов методу {@link CategoryRepository#findAll()}.
     * </p>
     *
     * @return список всех категорий
     */
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Находит категорию по её идентификатору.
     * <p>
     * Передает вызов методу {@link CategoryRepository#findById(Object)}.
     * </p>
     *
     * @param id идентификатор категории
     * @return найденная категория или null, если категория не найдена
     */
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    /**
     * Сохраняет категорию в базе данных.
     * <p>
     * Передает вызов методу {@link CategoryRepository#save(Object)}.
     * Перед вызовом этого метода рекомендуется проверить уникальность
     * названия категории с помощью метода {@link #existsByName(String)}.
     * </p>
     *
     * @param category категория для сохранения
     * @return сохраненная категория
     */
    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    /**
     * Обновляет существующую категорию.
     * <p>
     * Находит категорию по идентификатору, обновляет её название и описание,
     * затем сохраняет изменения. Если категория не найдена, выбрасывает исключение.
     * </p>
     *
     * @param id идентификатор обновляемой категории
     * @param categoryDetails новые данные категории
     * @return обновленная категория
     * @throws RuntimeException если категория с указанным идентификатором не найдена
     */
    public Category updateCategory(Long id, Category categoryDetails) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Категория не найдена"));

        category.setName(categoryDetails.getName());
        category.setDescription(categoryDetails.getDescription());

        return categoryRepository.save(category);
    }

    /**
     * Удаляет категорию по её идентификатору.
     * <p>
     * Перед удалением проверяет, есть ли у категории связанная мебель.
     * Если есть, выбрасывает исключение, предотвращая удаление категории
     * с товарами.
     * </p>
     *
     * @param id идентификатор удаляемой категории
     * @throws RuntimeException если категория не найдена или содержит мебель
     */
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Категория не найдена"));

        /** Проверка на наличие мебели в категории
         */
        if (!category.getFurnitureList().isEmpty()) {
            throw new RuntimeException("Нельзя удалить категорию, в которой есть мебель");
        }

        categoryRepository.deleteById(id);
    }

    /**
     * Проверяет, существует ли категория с указанным названием,
     * исключая категорию с заданным идентификатором.
     * <p>
     * Используется при обновлении категории для проверки, что новое название
     * не конфликтует с названиями других категорий.
     * </p>
     *
     * @param name проверяемое название
     * @param id идентификатор категории, которую следует исключить из проверки
     * @return true если существует другая категория с таким названием, иначе false
     */
    public boolean existsByNameAndIdNot(String name, Long id) {
        List<Category> categories = categoryRepository.findByNameContainingIgnoreCase(name);
        return categories.stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(name) && !c.getId().equals(id));
    }

    /**
     * Проверяет, существует ли категория с указанным названием.
     * <p>
     * Передает вызов методу {@link CategoryRepository#existsByName(String)}.
     * Используется при создании новой категории для проверки уникальности названия.
     * </p>
     *
     * @param name название для проверки
     * @return true если категория с таким названием существует, иначе false
     */
    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }

    /**
     * Находит категории, название которых содержит указанную строку.
     * <p>
     * Передает вызов методу {@link CategoryRepository#findByNameContainingIgnoreCase(String)}.
     * Поиск нечувствителен к регистру.
     * </p>
     *
     * @param name строка для поиска
     * @return список найденных категорий
     */
    public List<Category> searchByName(String name) {
        return categoryRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Получает общее количество категорий в базе данных.
     * <p>
     * Делегирует вызов методу {@link CategoryRepository#count()}.
     * </p>
     *
     * @return количество категорий
     */
    public long getCategoryCount() {
        return categoryRepository.count();
    }
}