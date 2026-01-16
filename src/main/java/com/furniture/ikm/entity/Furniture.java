package com.furniture.ikm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Сущность, представляющая предмет мебели.
 * <p>
 * Эта сущность отображается на таблицу "furniture" в базе данных и представляет
 * конкретный предмет мебели на складе. Каждый предмет мебели принадлежит к определенной
 * категории и может иметь нескольких поставщиков.
 * </p>
 * <p>
 * Сущность включает различные атрибуты, такие как цена, цвет, гарантийный срок,
 * которые важны для учета и продажи мебели.
 * </p>
 */
@Entity
@Table(name = "furniture")
public class Furniture {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название обязательно")
    @Size(min = 2, max = 100)
    @Column(name = "name")
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @NotBlank(message = "Компания обязательна")
    @Size(min = 2, max = 100)
    @Column(name = "company")
    private String company;

    @NotNull(message = "Цена обязательна")
    @DecimalMin("0.01")
    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @NotBlank(message = "Цвет обязателен")
    @Size(min = 2, max = 50)
    @Pattern(regexp = "^[a-zA-Zа-яА-Я\\s\\-]+$", message = "Цвет может содержать только буквы, пробелы и дефисы")
    @Column(name = "color")
    private String color;

    @NotNull(message = "Срок гарантии обязателен")
    @Min(value = 0, message = "Срок гарантии не может быть отрицательным")
    @Max(value = 120, message = "Срок гарантии не может превышать 120 месяцев (10 лет)")
    @Column(name = "warranty_period", nullable = false)
    private Integer warrantyPeriod;

    @OneToMany(mappedBy = "furniture", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Supplier> suppliers = new ArrayList<>();

    public Furniture() {}

    /**
     * Конструктор для создания мебели с указанными параметрами.
     *
     * @param name название мебели
     * @param category категория мебели
     * @param company компания-производитель
     * @param price цена мебели
     * @param color цвет мебели
     * @param warrantyPeriod гарантийный срок в месяцах
     */
    public Furniture(String name, Category category, String company, BigDecimal price, String color, Integer warrantyPeriod) {
        this.name = name;
        this.category = category;
        this.company = company;
        this.price = price;
        this.color = color;
        this.warrantyPeriod = warrantyPeriod;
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

    public Category getCategory() {
        return category;
    }
    public void setCategory(Category category) {
        this.category = category;
    }

    public String getCompany() {
        return company;
    }
    public void setCompany(String company) {
        this.company = company;
    }

    public BigDecimal getPrice() {
        return price;
    }
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getColor() {
        return color;
    }
    public void setColor(String color) {
        this.color = color;
    }
    public Integer getWarrantyPeriod() {
        return warrantyPeriod;
    }
    public void setWarrantyPeriod(Integer warrantyPeriod) {
        this.warrantyPeriod = warrantyPeriod;
    }
    public List<Supplier> getSuppliers() {
        return suppliers;
    }
    public void setSuppliers(List<Supplier> suppliers) {
        this.suppliers = suppliers;
    }

    @Override
    public String toString() {
        return "Furniture{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category=" + (category != null ? category.getName() : "null") +
                ", company='" + company + '\'' +
                ", price=" + price +
                ", color='" + color + '\'' +
                ", warrantyPeriod=" + warrantyPeriod +
                ", suppliers=" + suppliers +
                '}';
    }
}