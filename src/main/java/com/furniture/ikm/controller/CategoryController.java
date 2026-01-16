package com.furniture.ikm.controller;

import com.furniture.ikm.entity.Category;
import com.furniture.ikm.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

import java.util.List;

/**
 * Контроллер для управления категориями мебели.
 * <p>
 * Этот класс обрабатывает HTTP-запросы, связанные с операциями CRUD (Create, Read, Update, Delete)
 * для сущности {@link Category}. Контроллер взаимодействует с пользователем через веб-интерфейс
 * и делегирует логику сервисному слою.
 * </p>
 * <p>
 * Все методы контроллера возвращают имена Thymeleaf шаблонов, которые отображаются пользователю.
 * Контроллер использует паттерн MVC (Model-View-Controller) для разделения ответственности.
 * </p>
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {
    private final CategoryService categoryService;

    /**
     * Конструктор контроллера категорий с внедрением зависимости сервиса.
     * @param categoryService сервис для работы с категориями
     */
    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * Выполняет поиск категорий по ключевому слову.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /categories/search}. Если ключевое слово
     * не указано или пустое, возвращает все категории. В противном случае выполняет
     * поиск категорий по частичному совпадению названия.
     * </p>
     *
     * @param searchQuery ключевое слово для поиска (опционально)
     * @param model объект для передачи данных в представление
     * @return имя Thymeleaf шаблона "categories/list"
     */
    @GetMapping("/search")
    public String searchCategories(@RequestParam(value = "searchQuery", required = false) String searchQuery,
                                   Model model) {
        List<Category> categories;

        /** Если ключевое слово указано и не пустое, выполняем поиск
         */
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            categories = categoryService.searchByName(searchQuery.trim());
            model.addAttribute("searchQuery", searchQuery);
        } else {
            /** Если ключевое слово пустое, показываем все категории
             */
            categories = categoryService.getAllCategories();
        }

        model.addAttribute("categories", categories);
        model.addAttribute("categoryCount", categories.size());
        return "categories/list";
    }

    /**
     * Отображает список всех категорий.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /categories}. Получает все категории
     * из базы данных через сервисный слой и добавляет их в модель для отображения
     * в Thymeleaf шаблоне.
     * </p>
     *
     * @param model объект для передачи данных в представление
     * @return имя Thymeleaf шаблона "categories/list"
     */
    @GetMapping
    public String listCategories(Model model) {
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("categoryCount", categories.size());
        return "categories/list";
    }

    /**
     * Отображает детальную информацию о категории.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /categories/view/{id}}. Находит категорию
     * по указанному идентификатору. Если категория не найдена, перенаправляет на список категорий
     * с сообщением об ошибке.
     * </p>
     *
     * @param id идентификатор просматриваемой категории
     * @param model объект для передачи данных в представление
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @return имя Thymeleaf шаблона "categories/view" или перенаправление на "/categories"
     */
    @GetMapping("/view/{id}")
    public String viewCategory(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryService.getCategoryById(id);
        /** Если категория не найдена, перенаправляем с сообщением об ошибке
         */
        if (category == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Категория не найдена");
            return "redirect:/categories";
        }
        model.addAttribute("category", category);
        return "categories/view";
    }

    /**
     * Отображает форму для создания новой категории.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /categories/new}. Создает новый
     * пустой объект {@link Category} и добавляет его в модель для привязки к форме.
     * </p>
     *
     * @param model объект для передачи данных в представление
     * @return имя Thymeleaf шаблона "categories/form"
     */
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("action", "create");
        return "categories/form";
    }

    /**
     * Обрабатывает создание новой категории.
     * <p>
     * Обрабатывает POST-запрос по адресу {@code /categories}. Выполняет несколько шагов:
     * </p>
     * <ol>
     *   <li>Валидация данных с использованием аннотаций Bean Validation</li>
     *   <li>Проверка уникальности названия категории</li>
     *   <li>Сохранение категории в базе данных</li>
     *   <li>Перенаправление с сообщением об успехе или ошибке</li>
     * </ol>
     *
     * @param category объект категории, заполненный из формы
     * @param result объект для хранения ошибок валидации
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @param model объект для передачи данных в представление
     * @return имя Thymeleaf шаблона "categories/form" при ошибках или перенаправление на "/categories"
     */
    @PostMapping
    public String createCategory(@Valid @ModelAttribute("category") Category category, BindingResult result, RedirectAttributes redirectAttributes, Model model) {
        model.addAttribute("action", "create");
        /** Если есть ошибки валидации, возвращаем форму с сообщениями об ошибках
         */
        if (result.hasErrors()) {
            return "categories/form";
        }

        /** Проверка уникальности названия для новой категории
         */
        if (categoryService.existsByName(category.getName())) {
            result.rejectValue("name", "error.category", "Категория с таким именем уже существует");
            return "categories/form";
        }

        categoryService.saveCategory(category);
        redirectAttributes.addFlashAttribute("successMessage",
                "Категория '" + category.getName() + "' успешно добавлена!");
        return "redirect:/categories";
    }

    /**
     * Отображает форму для редактирования существующей категории.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /categories/edit/{id}}. Находит категорию
     * по указанному идентификатору и, если она существует, добавляет ее в модель
     * для предзаполнения формы. Если категория не найдена, перенаправляет на список категорий
     * с сообщением об ошибке.
     * </p>
     *
     * @param id идентификатор редактируемой категории
     * @param model объект для передачи данных в представление
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @return имя Thymeleaf шаблона "categories/form" или перенаправление на "/categories"
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model,RedirectAttributes redirectAttributes) {
        Category category = categoryService.getCategoryById(id);
        /** Если категория не найдена, перенаправляем с сообщением об ошибке
         */
        if (category == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Категория не найдена");
            return "redirect:/categories";
        }
        model.addAttribute("category", category);
        model.addAttribute("action", "edit");
        return "categories/form";
    }

    /**
     * Обрабатывает обновление существующей категории.
     * <p>
     * Обрабатывает POST-запрос по адресу {@code /categories/update/{id}}. Выполняет несколько шагов:
     * </p>
     * <ol>
     *   <li>Валидация данных с использованием аннотаций Bean Validation</li>
     *   <li>Проверка уникальности названия с учетом текущей категории</li>
     *   <li>Обновление категории в базе данных</li>
     *   <li>Перенаправление с сообщением об успехе или ошибке</li>
     * </ol>
     *
     * @param id идентификатор обновляемой категории
     * @param category объект категории с обновленными данными
     * @param result объект для хранения ошибок валидации
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @param model объект для передачи данных в представление
     * @return имя Thymeleaf шаблона "categories/form" при ошибках или перенаправление на "/categories"
     */
    @PostMapping("/update/{id}")
    public String updateCategory(@PathVariable("id") Long id, @Valid @ModelAttribute("category") Category category, BindingResult result, RedirectAttributes redirectAttributes,Model model) {
        model.addAttribute("action", "edit");
        /** Если есть ошибки валидации, возвращаем форму с сообщениями об ошибках
         */
        if (result.hasErrors()) {
            category.setId(id);
            return "categories/form";
        }
        /** Проверка уникальности названия с исключением текущей категории
         */
        if (categoryService.existsByNameAndIdNot(category.getName(), id)) {
            result.rejectValue("name", "error.category", "Категория с таким именем уже существует");
            category.setId(id);
            return "categories/form";
        }

        try {
            categoryService.updateCategory(id, category);
            redirectAttributes.addFlashAttribute("successMessage", "Категория '" + category.getName() + "' успешно обновлена!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/categories";
    }

    /**
     * Удаляет категорию по идентификатору.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /categories/delete/{id}}. Пытается удалить
     * категорию, но только если нет связанной мебели в этой категории (проверка выполняется
     * в сервисном слое). Если удаление невозможно, возвращается сообщение об ошибке.
     * </p>
     *
     * @param id идентификатор удаляемой категории
     * @param redirectAttributes атрибуты для передачи данных при перенаправлении
     * @return перенаправление на "/categories" с сообщением об успехе или ошибке
     */
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable("id") Long id,
                                 RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryService.getCategoryById(id);
            /** Если категория не найдена, перенаправляем с сообщением об ошибке
             */
            if (category == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Категория не найдена");
                return "redirect:/categories";
            }
            categoryService.deleteCategory(id);
            redirectAttributes.addFlashAttribute("successMessage", "Категория '" + category.getName() + "' успешно удалена!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при удалении: " + e.getMessage());
        }
        return "redirect:/categories";
    }

    /**
     * Перенаправляет с корневого пути категорий на основной список.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /categories/}. Просто перенаправляет
     * на основной список категорий для удобства навигации.
     * </p>
     *
     * @return перенаправление на "/categories"
     */
    @GetMapping("/")
    public String redirectToCategories() {
        return "redirect:/categories";
    }
}