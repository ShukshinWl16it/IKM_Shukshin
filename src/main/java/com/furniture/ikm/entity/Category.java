package com.furniture.ikm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Сущность, представляющая категорию мебели.
 * <p>
 * Эта сущность отображается на таблицу "categories" в базе данных и представляет
 * категорию, к которой может принадлежать мебель. Каждая категория имеет уникальное
 * название и описание, а также может содержать несколько предметов мебели.
 * </p>
 * <p>
 * Сущность использует аннотации JPA для маппинга на базу данных и аннотации
 * Bean Validation для проверки корректности данных.
 * </p>
 */
@Entity
@Table(name="categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название категории обязательно")
    @Size(min = 2, max = 100)
    @Column(unique = true)
    private String name;

    @Size(max = 500)
    private String description;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Furniture> furnitureList = new ArrayList<>();

    public Category() {}

    /**
     * Конструктор для создания категории с указанными параметрами.
     *
     * @param name название категории
     * @param description описание категории
     */
    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public List<Furniture> getFurnitureList() {
        return furnitureList;
    }
    public void setFurnitureList(List<Furniture> furnitureList) {
        this.furnitureList = furnitureList;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", furnitureList=" + furnitureList +
                '}';
    }

}