package com.furniture.ikm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Главный класс приложения системы управления складом мебели IKM.
 * <p>
 * Этот класс является точкой входа в Spring Boot приложение.
 * Аннотация {@link SpringBootApplication} объединяет три аннотации:
 * </p>
 * <ul>
 *   <li>{@link org.springframework.boot.autoconfigure.SpringBootApplication} - включает автоконфигурацию Spring Boot</li>
 *   <li>{@link org.springframework.context.annotation.ComponentScan} - сканирует компоненты в пакете и его подпакетах</li>
 *   <li>{@link org.springframework.context.annotation.Configuration} - отмечает класс как источник определений bean-компонентов</li>
 * </ul>
 * <p>
 * При запуске этого класса Spring Boot автоматически:
 * </p>
 * <ul>
 *   <li>Настраивает встроенный веб-сервер Tomcat</li>
 *   <li>Создает и настраивает контекст Spring</li>
 *   <li>Сканирует и регистрирует все компоненты приложения</li>
 *   <li>Настраивает базу данных (если указаны параметры подключения)</li>
 *   <li>Запускает приложение на указанном порту (по умолчанию 8080)</li>
 * </ul>
 */
@SpringBootApplication
public class IKMApplication {

    /**
     * Точка входа в приложение.
     * <p>
     * Этот метод запускает Spring Boot приложение, передавая класс приложения
     * и аргументы командной строки методу {@link SpringApplication#run(Class, String...)}.
     * </p>
     *
     * @param args аргументы командной строки, которые могут быть использованы
     *             для настройки приложения (например, порт сервера, профиль и т.д.)
     */
    public static void main(String[] args) {
        SpringApplication.run(IKMApplication.class, args);
    }

}