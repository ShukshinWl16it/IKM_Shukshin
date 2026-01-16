package com.furniture.ikm.service;

import com.furniture.ikm.entity.Supplier;
import com.furniture.ikm.repository.SupplierRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с поставщиками мебели.
 * <p>
 * Этот класс инкапсулирует бизнес-логику, связанную с операциями над поставщиками.
 * Сервис использует репозиторий {@link SupplierRepository} для доступа к данным
 * и добавляет дополнительную логику.
 * </p>
 * <p>
 * Все методы сервиса выполняются в транзакционном контексте благодаря аннотации
 * {@link Transactional}, что обеспечивает целостность данных.
 * </p>
 */
@Service
@Transactional
public class SupplierService {
    private final SupplierRepository supplierRepository;

    @Autowired
    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    /**
     * Получает всех поставщиков из базы данных.
     * <p>
     * Передает вызов методу {@link SupplierRepository#findAll()}.
     * </p>
     *
     * @return список всех поставщиков
     */
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    /**
     * Находит поставщика по его идентификатору.
     * <p>
     * Передает вызов методу {@link SupplierRepository#findById(Object)}.
     * </p>
     *
     * @param id идентификатор поставщика
     * @return найденный поставщик или null, если поставщик не найдена
     */
    public Supplier getSupplierById(Long id) {
        return supplierRepository.findById(id).orElse(null);
    }

    /**
     * Сохраняет поставщика в базе данных.
     * <p>
     * Передает вызов методу {@link SupplierRepository#save(Object)}.
     * </p>
     *
     * @param supplier поставщик для сохранения
     * @return сохраненный поставщик
     */
    public Supplier saveSupplier(Supplier supplier) {
        return supplierRepository.save(supplier);
    }

    /**
     * Обновляет существующего поставщика.
     * <p>
     * Находит поставщика по идентификатору, обновляет его атрибуты,
     * затем сохраняет изменения. Если поставщик не найден, выбрасывает исключение.
     * </p>
     *
     * @param id идентификатор обновляемого поставщика
     * @param supplierDetails новые данные поставщика
     * @return обновленный поставщик
     * @throws RuntimeException если поставщик с указанным идентификатором не найдена
     */
    public Supplier updateSupplier(Long id, Supplier supplierDetails) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Поставщик не найден"));

        supplier.setSupplierName(supplierDetails.getSupplierName());
        supplier.setContactPhone(supplierDetails.getContactPhone());
        supplier.setDeliveryTime(supplierDetails.getDeliveryTime());
        supplier.setFurniture(supplierDetails.getFurniture());

        return supplierRepository.save(supplier);
    }

    /**
     * Удаляет поставщика по его идентификатору.
     * <p>
     * Передает вызов методу {@link SupplierRepository#deleteById(Object)}.
     * </p>
     *
     * @param id идентификатор удаляемого поставщика
     */
    public void deleteSupplier(Long id) {
        supplierRepository.deleteById(id);
    }

    /**
     * Находит поставщиков, название которых содержит указанную строку.
     * <p>
     * Передает вызов методу {@link SupplierRepository#findBySupplierNameContainingIgnoreCase(String)}.
     * Поиск нечувствителен к регистру.
     * </p>
     *
     * @param name строка для поиска
     * @return список найденных поставщиков
     */
    public List<Supplier> searchByName(String name) {
        return supplierRepository.findBySupplierNameContainingIgnoreCase(name);
    }

    /**
     * Находит поставщиков, связанных с мебелью, название которой содержит указанную строку.
     * <p>
     * Если строка поиска пустая или null, возвращает всех поставщиков.
     * В противном случае делегирует вызов пользовательскому запросу.
     * </p>
     *
     * @param furnitureName строка для поиска в названии мебели
     * @return список найденных поставщиков
     */
    public List<Supplier> searchByFurnitureName(String furnitureName) {
        if (furnitureName == null || furnitureName.trim().isEmpty()) {
            return getAllSuppliers();
        }
        return supplierRepository.findByFurnitureNameContainingIgnoreCase(furnitureName.trim());
    }

    /**
     * Получает общее количество поставщиков в базе данных.
     * <p>
     * Передает вызов методу {@link SupplierRepository#count()}.
     * </p>
     *
     * @return количество поставщиков
     */
}