package com.furniture.ikm.controller;

import com.furniture.ikm.entity.Supplier;
import com.furniture.ikm.entity.Furniture;
import com.furniture.ikm.service.SupplierService;
import com.furniture.ikm.service.FurnitureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Контроллер для управления поставщиками мебели в системе закупок.
 * <p>
 * Управляет информацией о компаниях-поставщиках, которые доставляют мебель на склад.
 * Каждый поставщик привязан к конкретному товару, что позволяет отслеживать
 * цепочку поставок и оперативно решать вопросы с доставкой и качеством.
 * </p>
 * <p>
 * <strong>Бизнес-значение:</strong>
 * <ul>
 *   <li>Учет сроков поставки для планирования продаж</li>
 *   <li>Хранение контактной информации для экстренной связи</li>
 *   <li>Анализ надежности поставщиков по истории поставок</li>
 *   <li>Управление альтернативными поставщиками для critical товаров</li>
 * </ul>
 * </p>
 */
@Controller
@RequestMapping("/suppliers")
public class SupplierController {

    private final SupplierService supplierService;
    private final FurnitureService furnitureService;

    /**
     * Конструктор контроллера поставщиков.
     * <p>
     * Внедряет зависимости для работы с поставщиками и товарами,
     * обеспечивая связь между поставщиком и поставляемым товаром.
     * </p>
     *
     * @param supplierService сервис управления поставщиками
     * @param furnitureService сервис управления товарами
     */
    @Autowired
    public SupplierController(SupplierService supplierService, FurnitureService furnitureService) {
        this.supplierService = supplierService;
        this.furnitureService = furnitureService;
    }

    /**
     * Список всех поставщиков компании.
     * <p>
     * Используется отделом закупок для:
     * <ul>
     *   <li>Анализа базы поставщиков</li>
     *   <li>Планирования переговоров о условиях поставки</li>
     *   <li>Оценки зависимости от ключевых поставщиков</li>
     *   <li>Подготовки отчетов для руководства</li>
     * </ul>
     * </p>
     *
     * @param model содержит всех поставщиков и их количество
     * @return шаблон supplier/supplier-list
     */
    @GetMapping
    public String listSuppliers(Model model) {
        List<Supplier> suppliers = supplierService.getAllSuppliers();
        model.addAttribute("suppliers", suppliers);
        model.addAttribute("supplierCount", suppliers.size());
        return "supplier/supplier-list";
    }

    /**
     * Поиск поставщиков по различным критериям.
     * <p>
     * Поддерживает два типа поиска:
     * <ul>
     *   <li><strong>По названию поставщика</strong> - быстрый поиск конкретного поставщика</li>
     *   <li><strong>По названию товара</strong> - поиск всех поставщиков конкретного товара,
     *       что критически важно при смене поставщика или поиске альтернатив</li>
     * </ul>
     * </p>
     *
     * @param searchQuery ключевое слово для поиска
     * @param searchType тип поиска: name (поставщик) или furniture (товар)
     * @param model содержит результаты поиска
     * @return шаблон supplier/supplier-list
     */
    @GetMapping("/search")
    public String searchSuppliers(
            @RequestParam(value = "searchQuery", required = false) String searchQuery,
            @RequestParam(value = "searchType", defaultValue = "name") String searchType,
            Model model) {

        List<Supplier> searchResults;
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            searchResults = supplierService.getAllSuppliers();
        } else {
            String normalizedQuery = searchQuery.trim();
            if ("furniture".equals(searchType)) {
                // Поиск поставщиков по товару - для анализа цепочки поставок
                searchResults = supplierService.searchByFurnitureName(normalizedQuery);
            } else {
                // Поиск по названию поставщика (по умолчанию)
                searchResults = supplierService.searchByName(searchQuery);
            }
        }

        model.addAttribute("suppliers", searchResults);
        model.addAttribute("supplierCount", searchResults.size());
        model.addAttribute("searchQuery", searchQuery);
        model.addAttribute("searchType", searchType);

        return "supplier/supplier-list";
    }

    /**
     * Карточка поставщика с детальной информацией.
     * <p>
     * Отображает полную информацию о поставщике, включая:
     * <ul>
     *   <li>Контактный телефон для экстренной связи</li>
     *   <li>Срок поставки для планирования заказов</li>
     *   <li>Поставляемый товар для проверки ассортимента</li>
     * </ul>
     * Используется менеджерами по закупкам при работе с поставщиками.
     * </p>
     *
     * @param id идентификатор поставщика
     * @param model содержит информацию о поставщике
     * @param redirectAttributes сообщения об ошибках
     * @return шаблон supplier/supplier-view
     */
    @GetMapping("/view/{id}")
    public String viewSupplier(@PathVariable("id") Long id, Model model,RedirectAttributes redirectAttributes) {
        Supplier supplier = supplierService.getSupplierById(id);
        if (supplier == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Поставщик не найден");
            return "redirect:/suppliers";
        }
        model.addAttribute("supplier", supplier);
        return "supplier/supplier-view";
    }

    /**
     * Форма добавления нового поставщика.
     * <p>
     * Используется при:
     * <ul>
     *   <li>Начале работы с новым поставщиком</li>
     *   <li>Добавлении альтернативного поставщика для существующего товара</li>
     *   <li>Регистрации поставщика для нового товара</li>
     * </ul>
     * Загружает список всех товаров для привязки поставщика.
     * </p>
     *
     * @param model инициализирует пустой объект поставщика и список товаров
     * @return шаблон supplier/supplier-form
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("supplier", new Supplier());
        model.addAttribute("furnitureList", furnitureService.getAllFurniture());
        model.addAttribute("action", "create");
        return "supplier/supplier-form";
    }

    /**
     * Регистрация нового поставщика в системе.
     * <p>
     * Ключевые бизнес-правила:
     * <ol>
     *   <li>Обязательная привязка к существующему товару</li>
     *   <li>Валидация телефонного номера в российском формате</li>
     *   <li>Проверка минимального срока поставки (не менее 1 дня)</li>
     * </ol>
     * Телефон проверяется особо тщательно - это критический канал связи.
     * </p>
     *
     * @param supplier данные нового поставщика
     * @param result ошибки валидации
     * @param furnitureId идентификатор товара, который поставляет поставщик
     * @param model контекст для возврата при ошибках
     * @param redirectAttributes сообщение об успешной регистрации
     * @return редирект на список поставщиков или форма при ошибке
     */
    @PostMapping
    public String createSupplier(@Valid @ModelAttribute("supplier") Supplier supplier,
                                 BindingResult result,
                                 @RequestParam(value = "furnitureId", required = false) Long furnitureId,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        model.addAttribute("action", "create");
        model.addAttribute("furnitureList", furnitureService.getAllFurniture());
        if (furnitureId == null) {
            result.rejectValue("furniture", "error.supplier", "Мебель обязательна");
        }

        if (result.hasErrors()) {
            System.out.println("Validation errors: " + result.getAllErrors());
            return "supplier/supplier-form";
        }

        // Проверка телефона (более гибкая)
        if (supplier.getContactPhone() != null && !supplier.getContactPhone().isEmpty()) {
            // Убираем все нецифровые символы кроме +
            String phone = supplier.getContactPhone().replaceAll("[^0-9+]", "");
            // Проверяем российский формат для надежности связи
            if (!phone.matches("^\\+?[78]\\d{10}$")) {
                result.rejectValue("contactPhone", "error.supplier",
                        "Некорректный формат телефона. Пример: +79991234567 или 89991234567");
                return "supplier/supplier-form";
            }
        }

        // Находим мебель для установки связи
        Furniture furniture = furnitureService.getFurnitureById(furnitureId);
        if (furniture == null) {
            result.rejectValue("furniture", "error.supplier", "Мебель не найдена");
            return "supplier/supplier-form";
        }

        supplier.setFurniture(furniture);
        supplierService.saveSupplier(supplier);

        redirectAttributes.addFlashAttribute("successMessage","Поставщик '" + supplier.getSupplierName() + "' успешно добавлен!");
        return "redirect:/suppliers";
    }

    /**
     * Форма редактирования данных поставщика.
     * <p>
     * Используется для:
     * <ul>
     *   <li>Обновления контактной информации у поставщика</li>
     *   <li>Корректировки сроков поставки при изменении </li>
     *   <li>Изменения привязки к товару </li>
     * </ul>
     * </p>
     *
     * @param id идентификатор редактируемого поставщика
     * @param model заполняет форму текущими данными поставщика
     * @param redirectAttributes сообщения об ошибках
     * @return шаблон supplier/supplier-form
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Supplier supplier = supplierService.getSupplierById(id);
        if (supplier == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Поставщик не найден");
            return "redirect:/suppliers";
        }
        model.addAttribute("supplier", supplier);
        model.addAttribute("furnitureList", furnitureService.getAllFurniture());
        model.addAttribute("action", "edit");
        return "supplier/supplier-form";
    }

    /**
     * Обновление информации о поставщике.
     * <p>
     * Проверяет корректность обновленных данных, особенно телефона.
     * </p>
     *
     * @param id идентификатор обновляемого поставщика
     * @param supplier новые данные поставщика
     * @param result ошибки валидации
     * @param furnitureId новый привязанный товар (если изменен)
     * @param model контекст для возврата
     * @param redirectAttributes сообщение о результате
     * @return редирект на список или форма при ошибке
     */
    @PostMapping("/update/{id}")
    public String updateSupplier(@PathVariable("id") Long id,
                                 @Valid @ModelAttribute("supplier") Supplier supplier,
                                 BindingResult result,
                                 @RequestParam(value = "furnitureId", required = false) Long furnitureId,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

        model.addAttribute("action", "edit");
        model.addAttribute("furnitureList",  furnitureService.getAllFurniture());
        if (furnitureId == null) {
            result.rejectValue("furniture", "error.supplier", "Мебель обязательна");
        }

        if (result.hasErrors()) {
            System.out.println("Validation errors: " + result.getAllErrors());
            supplier.setId(id);
            return "supplier/supplier-form";
        }
        // Проверка телефона
        if (supplier.getContactPhone() != null && !supplier.getContactPhone().isEmpty()) {
            String phone = supplier.getContactPhone().replaceAll("[^0-9+]", "");
            if (!phone.matches("^\\+?[78]\\d{10}$")) {
                result.rejectValue("contactPhone", "error.supplier",
                        "Некорректный формат телефона. Пример: +79991234567");
                return "supplier/supplier-form";
            }
        }

        // Находим мебель для обновления связи
        Furniture furniture = furnitureService.getFurnitureById(furnitureId);
        if (furniture == null) {
            result.rejectValue("furniture", "error.supplier", "Мебель не найдена");
            supplier.setId(id);
            return "supplier/supplier-form";
        }
        try {
            supplier.setFurniture(furniture);
            supplierService.updateSupplier(id, supplier);
            redirectAttributes.addFlashAttribute("successMessage","Поставщик '" + supplier.getSupplierName() + "' успешно обновлен!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/suppliers";
    }

    /**
     * Удаление поставщика из системы.
     * <p>
     * Используется при:
     * <ul>
     *   <li>Ликвидации компании-поставщика</li>
     *   <li>Удалении дублирующих записей</li>
     * </ul>
     * Удаление поставщика не влияет на привязанный товар,
     * что позволяет сохранить историю поставок.
     * </p>
     *
     * @param id идентификатор удаляемого поставщика
     * @param redirectAttributes сообщение о результате
     * @return редирект на список поставщиков
     */
    @GetMapping("/delete/{id}")
    public String deleteSupplier(@PathVariable("id") Long id,
                                 RedirectAttributes redirectAttributes) {
        try {
            Supplier supplier = supplierService.getSupplierById(id);
            if (supplier == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Поставщик не найден");
                return "redirect:/suppliers";
            }
            supplierService.deleteSupplier(id);
            redirectAttributes.addFlashAttribute("successMessage","Поставщик '" + supplier.getSupplierName() + "' успешно удален!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/suppliers";
    }
}