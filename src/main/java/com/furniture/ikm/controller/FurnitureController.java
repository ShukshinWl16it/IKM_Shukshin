package com.furniture.ikm.controller;

import com.furniture.ikm.entity.Category;
import com.furniture.ikm.entity.Furniture;
import com.furniture.ikm.service.FurnitureService;
import com.furniture.ikm.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.List;

/**
 * Контроллер для управления мебелью.
 * <p>
 * Этот класс обрабатывает HTTP-запросы, связанные с операциями CRUD (Create, Read, Update, Delete)
 * для сущности {@link Furniture}. Контроллер взаимодействует с пользователем через веб-интерфейс
 * и делегирует бизнес-логику сервисному слою.
 * </p>
 * <p>
 * Все методы контроллера возвращают имена Thymeleaf шаблонов, которые отображаются пользователю.
 * Контроллер использует паттерн MVC (Model-View-Controller) для разделения ответственности.
 * </p>
 */
@Controller
@RequestMapping("/furniture")
public class FurnitureController {

    private final FurnitureService furnitureService;
    private final CategoryService categoryService;

    /**
     * Конструктор контроллера мебели с внедрением зависимостей.
     *
     * @param furnitureService сервис для работы с мебелью
     * @param categoryService сервис для работы с категориями
     */
    @Autowired
    public FurnitureController(FurnitureService furnitureService, CategoryService categoryService) {
        this.furnitureService = furnitureService;
        this.categoryService = categoryService;
    }

    /**
     * Отображает список всей мебели.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /furniture}. Получает всю мебель
     * из базы данных через сервисный слой и добавляет ее в модель для отображения
     * в Thymeleaf шаблоне.
     * </p>
     *
     * @param model объект для передачи данных в представление
     * @return имя Thymeleaf шаблона "furniture/furniture-list"
     */
    @GetMapping
    public String listFurniture(Model model) {
        List<Furniture> furnitureList = furnitureService.getAllFurniture();
        model.addAttribute("furnitureList", furnitureList);
        model.addAttribute("furnitureCount", furnitureList.size());
        return "furniture/furniture-list";
    }

    /**
     * Отображает детальную информацию о мебели.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /furniture/view/{id}}. Находит мебель
     * по указанному идентификатору. Если мебель не найдена, перенаправляет на список мебели
     * с сообщением об ошибке.
     * </p>
     *
     * @param id идентификатор просматриваемой мебели
     * @param model объект для передачи данных в представление
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @return имя Thymeleaf шаблона "furniture/furniture-view" или перенаправление на "/furniture"
     */
    @GetMapping("/view/{id}")
    public String viewFurniture(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Furniture furniture = furnitureService.getFurnitureById(id);
        /** Если мебель не найдена, перенаправляем с сообщением об ошибке
         */
        if (furniture == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Мебель не найдена");
            return "redirect:/furniture";
        }

        model.addAttribute("furniture", furniture);
        return "furniture/furniture-view";
    }

    /**
     * Отображает форму для создания новой мебели.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /furniture/new}. Создает новый
     * пустой объект {@link Furniture} и добавляет его в модель для привязки к форме.
     * Также загружает все категории для выбора в форме.
     * </p>
     *
     * @param model объект для передачи данных в представление
     * @return имя Thymeleaf шаблона "furniture/furniture-form"
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        /** Загружаем список категорий для выбора в форме
         */
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("furniture", new Furniture());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("action", "create");
        return "furniture/furniture-form";
    }

    /**
     * Выполняет поиск мебели по различным критериям.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /furniture/search}. Поддерживает поиск
     * по названию, компании, цвету или категории. Если ключевое слово не указано,
     * возвращает всю мебель.
     * </p>
     *
     * @param searchQuery ключевое слово для поиска (опционально)
     * @param searchType тип поиска: name, company, color, category
     * @param model объект для передачи данных в представление
     * @return имя Thymeleaf шаблона "furniture/furniture-list"
     */
    @GetMapping("/search")
    public String searchFurniture(@RequestParam(value = "searchQuery", required = false) String searchQuery,
                                  @RequestParam(value = "searchType", required = false, defaultValue = "name") String searchType,
                                  Model model) {
        List<Furniture> furnitureList;

        /** Если ключевое слово не указано, показываем всю мебель
         */
        if (searchQuery == null || searchQuery.trim().isEmpty()) {
            furnitureList = furnitureService.getAllFurniture();
        } else {
            /** Выбираем тип поиска в зависимости от параметра searchType
             */
            switch (searchType) {
                case "company":
                    furnitureList = furnitureService.searchByCompany(searchQuery);
                    break;
                case "color":
                    furnitureList = furnitureService.searchByColor(searchQuery);
                    break;
                case "category":
                    try {
                        Long categoryId = Long.parseLong(searchQuery);
                        furnitureList = furnitureService.searchByCategoryId(categoryId);
                    } catch (NumberFormatException e) {
                        furnitureList = List.of();
                    }
                    break;
                default: // "name"
                    furnitureList = furnitureService.searchByName(searchQuery);
                    break;
            }
        }
        model.addAttribute("furnitureList", furnitureList);
        model.addAttribute("furnitureCount", furnitureList.size());
        model.addAttribute("searchQuery", searchQuery);
        model.addAttribute("searchType", searchType);
        return "furniture/furniture-list";
    }

    /**
     * Обрабатывает создание новой мебели.
     * <p>
     * Обрабатывает POST-запрос по адресу {@code /furniture}. Выполняет несколько шагов:
     * </p>
     * <ol>
     *   <li>Валидация данных с использованием аннотаций Bean Validation</li>
     *   <li>Проверка корректности цены (должна быть больше 0)</li>
     *   <li>Нахождение категории по ID</li>
     *   <li>Сохранение мебели в базе данных</li>
     *   <li>Перенаправление с сообщением об успехе или ошибке</li>
     * </ol>
     *
     * @param furniture объект мебели, заполненный из формы
     * @param result объект для хранения ошибок валидации
     * @param categoryId идентификатор выбранной категории
     * @param model объект для передачи данных в представление
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @return имя Thymeleaf шаблона "furniture/furniture-form" при ошибках или перенаправление на "/furniture"
     */
    @PostMapping
    public String createFurniture(@Valid @ModelAttribute("furniture") Furniture furniture,
                                  BindingResult result,
                                  @RequestParam("categoryId") Long categoryId,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        model.addAttribute("action", "create");
        model.addAttribute("categories", categoryService.getAllCategories());
        /** Если есть ошибки валидации, возвращаем форму с сообщениями об ошибках
         */
        if (result.hasErrors()) {
            return "furniture/furniture-form";
        }

        /** Дополнительная проверка цены (должна быть больше 0)
         */
        if (furniture.getPrice() == null || furniture.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            result.rejectValue("price", "error.furniture", "Цена должна быть больше 0");
            return "furniture/furniture-form";
        }

        /** Находим категорию по ID
         */
        Category category = categoryService.getCategoryById(categoryId);
        if (category == null) {
            result.rejectValue("category", "error.furniture", "Категория не найдена");
            return "furniture/furniture-form";
        }
        furniture.setCategory(category);
        furnitureService.saveFurniture(furniture);
        redirectAttributes.addFlashAttribute("successMessage", "Мебель '" + furniture.getName() + "' успешно добавлена");
        return "redirect:/furniture";
    }

    /**
     * Отображает форму для редактирования существующей мебели.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /furniture/edit/{id}}. Находит мебель
     * по указанному идентификатору и, если она существует, добавляет ее в модель
     * для предзаполнения формы. Также загружает все категории для выбора.
     * Если мебель не найдена, перенаправляет на список мебели с сообщением об ошибке.
     * </p>
     *
     * @param id идентификатор редактируемой мебели
     * @param model объект для передачи данных в представление
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @return имя Thymeleaf шаблона "furniture/furniture-form" или перенаправление на "/furniture"
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Furniture furniture = furnitureService.getFurnitureById(id);
        /** Если мебель не найдена, перенаправляем с сообщением об ошибке
         */
        if (furniture == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Мебель не найдена");
            return "redirect:/furniture";
        }

        model.addAttribute("furniture", furniture);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("action", "edit");
        return "furniture/furniture-form";
    }

    /**
     * Обрабатывает обновление существующей мебели.
     * <p>
     * Обрабатывает POST-запрос по адресу {@code /furniture/update/{id}}. Выполняет несколько шагов:
     * </p>
     * <ol>
     *   <li>Валидация данных с использованием аннотаций Bean Validation</li>
     *   <li>Проверка корректности цены (должна быть больше 0)</li>
     *   <li>Проверка уникальности названия с учетом текущей мебели</li>
     *   <li>Нахождение категории по ID</li>
     *   <li>Обновление мебели в базе данных</li>
     *   <li>Перенаправление с сообщением об успехе или ошибке</li>
     * </ol>
     *
     * @param id идентификатор обновляемой мебели
     * @param furniture объект мебели с обновленными данными
     * @param result объект для хранения ошибок валидации
     * @param categoryId идентификатор выбранной категории
     * @param model объект для передачи данных в представление
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @return имя Thymeleaf шаблона "furniture/furniture-form" при ошибках или перенаправление на "/furniture"
     */
    @PostMapping("/update/{id}")
    public String updateFurniture(@PathVariable Long id,
                                  @Valid @ModelAttribute Furniture furniture,
                                  BindingResult result,
                                  @RequestParam Long categoryId,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {

        model.addAttribute("action", "edit");
        model.addAttribute("categories", categoryService.getAllCategories());

        /** Если есть ошибки валидации, возвращаем форму с сообщениями об ошибках
         */
        if (result.hasErrors()) {
            furniture.setId(id);
            return "furniture/furniture-form";
        }
        /** Проверка цены (должна быть больше 0)
         */
        if (furniture.getPrice() == null || furniture.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            result.rejectValue("price", "error.furniture", "Цена должна быть больше 0");
            furniture.setId(id);
            return "furniture/furniture-form";
        }
        /** Проверка уникальности названия с исключением текущей мебели
         */
        if (furnitureService.existsByNameAndIdNot(furniture.getName(), id)) {
            result.rejectValue("name", "error.furniture", "Мебель с таким названием уже существует");
            furniture.setId(id);
            return "furniture/furniture-form";
        }

        /** Находим категорию по ID
         */
        Category category = categoryService.getCategoryById(categoryId);
        if (category == null) {
            result.rejectValue("category", "error.furniture", "Категория не найдена");
            furniture.setId(id);
            return "furniture/furniture-form";
        }

        try {
            furniture.setCategory(category);
            furnitureService.updateFurniture(id, furniture);
            redirectAttributes.addFlashAttribute("successMessage", "Мебель '" + furniture.getName() + "' успешно обновлена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/furniture";
    }

    /**
     * Удаляет мебель по идентификатору.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /furniture/delete/{id}}. Пытается удалить
     * мебель, но только если нет связанных поставщиков у этой мебели. Если удаление невозможно,
     * возвращается сообщение об ошибке.
     * </p>
     *
     * @param id идентификатор удаляемой мебели
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @return перенаправление на "/furniture" с сообщением об успехе или ошибке
     */
    @GetMapping("/delete/{id}")
    public String deleteFurniture(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        try {
            Furniture furniture = furnitureService.getFurnitureById(id);
            /** Если мебель не найдена, перенаправляем с сообщением об ошибке
             */
            if (furniture == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Мебель не найдена");
                return "redirect:/furniture";
            }

            /** Проверка, что у мебели нет поставщиков
             */
            if (furniture.getSuppliers() != null && !furniture.getSuppliers().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage","Нельзя удалить мебель, у которой есть поставщики");
                return "redirect:/furniture";
            }

            furnitureService.deleteFurniture(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Мебель '" + furniture.getName() + "' успешно удалена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/furniture";
    }
}