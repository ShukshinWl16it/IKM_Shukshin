package com.furniture.ikm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Контроллер для главной страницы приложения.
 * <p>
 * Этот класс обрабатывает HTTP-запросы к корневому URL и предоставляет навигацию
 * на главную страницу системы управления мебелью.
 * </p>
 * <p>
 * Все методы контроллера возвращают имена Thymeleaf шаблонов, которые отображаются пользователю.
 * </p>
 */
@Controller
public class HomeController {

    /**
     * Отображает главную страницу приложения.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /}. Возвращает шаблон главной страницы,
     * который содержит общую информацию о системе и навигацию по разделам.
     * </p>
     *
     * @return имя Thymeleaf шаблона "index"
     */
    @GetMapping("/")
    public String home() {
        return "index";
    }

    /**
     * Альтернативный маршрут к главной странице.
     * <p>
     * Обрабатывает GET-запрос по адресу {@code /index}. Предоставляет дополнительный
     * URL для доступа к главной странице для удобства пользователей.
     * </p>
     *
     * @return имя Thymeleaf шаблона "index"
     */
    @GetMapping("/index")
    public String index() {
        return "index";
    }
}