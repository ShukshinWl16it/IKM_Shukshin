package com.furniture.ikm.service;

import com.furniture.ikm.entity.Furniture;
import com.furniture.ikm.repository.FurnitureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с мебелью.
 * <p>
 * Этот класс инкапсулирует логику, связанную с операциями над мебелью.
 * Сервис использует репозиторий {@link FurnitureRepository} для доступа к данным
 * и добавляет дополнительную логику, такую как проверки и обработку исключений.
 * </p>
 * <p>
 * Все методы сервиса выполняются в транзакционном контексте благодаря аннотации
 * {@link Transactional}, что обеспечивает целостность данных.
 * </p>
 */
@Service
@Transactional
public class FurnitureService {
    private final FurnitureRepository furnitureRepository;

    @Autowired
    public FurnitureService(FurnitureRepository furnitureRepository) {
        this.furnitureRepository = furnitureRepository;
    }

    /**
     * Получает всю мебель из базы данных с загруженными связанными сущностями.
     * <p>
     * Использует пользовательский запрос для оптимизации загрузки данных,
     * предотвращая проблему N+1 запросов.
     * </p>
     *
     * @return список всей мебели с категориями и поставщиками
     */
    public List<Furniture> getAllFurniture() {
        return furnitureRepository.findAllWithRelations();
    }

    /**
     * Находит мебель по её идентификатору.
     * <p>
     * Делегирует вызов методу {@link FurnitureRepository#findById(Object)}.
     * </p>
     *
     * @param id идентификатор мебели
     * @return найденная мебель или null, если мебель не найдена
     */
    public Furniture getFurnitureById(Long id) {
        return furnitureRepository.findById(id).orElse(null);
    }

    /**
     * Сохраняет мебель в базе данных.
     * <p>
     * Передает вызов методу {@link FurnitureRepository#save(Object)}.
     * </p>
     *
     * @param furniture мебель для сохранения
     * @return сохраненная мебель
     */
    public Furniture saveFurniture(Furniture furniture) {
        return furnitureRepository.save(furniture);
    }

    /**
     * Обновляет существующую мебель.
     * <p>
     * Находит мебель по идентификатору, обновляет её атрибуты,
     * затем сохраняет изменения. Если мебель не найдена, выбрасывает исключение.
     * </p>
     *
     * @param id идентификатор обновляемой мебели
     * @param furnitureDetails новые данные мебели
     * @return обновленная мебель
     * @throws RuntimeException если мебель с указанным идентификатором не найдена
     */
    public Furniture updateFurniture(Long id, Furniture furnitureDetails) {
        Furniture furniture = furnitureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Мебель не найдена с ID: " + id));

        furniture.setName(furnitureDetails.getName());
        furniture.setCompany(furnitureDetails.getCompany());
        furniture.setPrice(furnitureDetails.getPrice());
        furniture.setColor(furnitureDetails.getColor());
        furniture.setWarrantyPeriod(furnitureDetails.getWarrantyPeriod());
        furniture.setCategory(furnitureDetails.getCategory());

        return furnitureRepository.save(furniture);
    }

    /**
     * Удаляет мебель по её идентификатору.
     * <p>
     * Находит мебель по идентификатору, затем удаляет её.
     * Если мебель не найдена, выбрасывает исключение.
     * </p>
     *
     * @param id идентификатор удаляемой мебели
     * @throws RuntimeException если мебель с указанным идентификатором не найдена
     */
    public void deleteFurniture(Long id) {
        Furniture furniture = furnitureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Мебель не найдена"));
        furnitureRepository.deleteById(id);
    }

    /**
     * Находит мебель, название которой содержит указанную строку.
     * <p>
     * Передает вызов методу {@link FurnitureRepository#findByNameContainingIgnoreCase(String)}.
     * Поиск нечувствителен к регистру.
     * </p>
     *
     * @param name строка для поиска
     * @return список найденной мебели
     */
    public List<Furniture> searchByName(String name) {
        return furnitureRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Находит мебель, компания-производитель которой содержит указанную строку.
     * <p>
     * Передает вызов методу {@link FurnitureRepository#findByCompanyContainingIgnoreCase(String)}.
     * Поиск нечувствителен к регистру.
     * </p>
     *
     * @param company строка для поиска
     * @return список найденной мебели
     */
    public List<Furniture> searchByCompany(String company) {
        return furnitureRepository.findByCompanyContainingIgnoreCase(company);
    }

    /**
     * Находит мебель, цвет которой содержит указанную строку.
     * <p>
     * Передает вызов методу {@link FurnitureRepository#findByColorContainingIgnoreCase(String)}.
     * Поиск нечувствителен к регистру.
     * </p>
     *
     * @param color строка для поиска
     * @return список найденной мебели
     */
    public List<Furniture> searchByColor(String color) {
        return furnitureRepository.findByColorContainingIgnoreCase(color);
    }

    /**
     * Находит мебель, принадлежащую указанной категории.
     * <p>
     * Делегирует вызов методу {@link FurnitureRepository#findByCategoryId(Long)}.
     * </p>
     *
     * @param categoryId идентификатор категории
     * @return список мебели в указанной категории
     */
    public List<Furniture> searchByCategoryId(Long categoryId) {
        return furnitureRepository.findByCategoryId(categoryId);
    }

    /**
     * Получает общее количество мебели в базе данных.
     * <p>
     * Делегирует вызов методу {@link FurnitureRepository#count()}.
     * </p>
     *
     * @return количество мебели
     */
    public long getFurnitureCount() {
        return furnitureRepository.count();
    }

    /**
     * Проверяет, существует ли мебель с указанным названием,
     * исключая мебель с заданным идентификатором.
     * <p>
     * Используется при обновлении мебели для проверки, что новое название
     * не конфликтует с названиями другой мебели.
     * </p>
     *
     * @param name проверяемое название
     * @param id идентификатор мебели, которую следует исключить из проверки
     * @return true если существует другая мебель с таким названием, иначе false
     */
    public boolean existsByNameAndIdNot(String name, Long id) {
        List<Furniture> furnitureList = furnitureRepository.findByNameContainingIgnoreCase(name);
        return furnitureList.stream()
                .anyMatch(f -> f.getName().equalsIgnoreCase(name) && !f.getId().equals(id));
    }
}