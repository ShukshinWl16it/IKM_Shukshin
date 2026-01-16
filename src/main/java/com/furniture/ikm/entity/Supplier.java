package com.furniture.ikm.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * Сущность, представляющая поставщика мебели.
 * <p>
 * Эта сущность отображается на таблицу "suppliers" в базе данных и представляет
 * поставщика, который поставляет определенный предмет мебели. Каждый поставщик
 * связан с конкретным предметом мебели и содержит контактную информацию.
 * </p>
 * <p>
 * Сущность включает информацию о названии поставщика, контактном телефоне
 * и сроке поставки в днях.
 * </p>
 */
@Entity
@Table(name = "suppliers")
public class Supplier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "furniture_id", nullable = false)
    private Furniture furniture;

    @NotBlank(message = "Название поставщика обязательно")
    @Size(min = 2, max = 150)
    @Column(name = "supplier_name")
    private String supplierName;

    @Pattern(regexp = "^\\+?[78][-\\(]?\\d{3}\\)?-?\\d{3}-?\\d{2}-?\\d{2}$",
            message = "Некорректный номер телефона")
    @Column(name = "contact_phone")
    private String contactPhone;

    @Min(value = 1, message = "Срок поставки должен быть не менее 1 дня")
    @Column(name = "delivery_time")
    private Integer deliveryTime;

    public Supplier() {}

    /**
     * Конструктор для создания поставщика с указанными параметрами.
     *
     * @param furniture предмет мебели, который поставляет поставщик
     * @param supplierName название поставщика
     * @param contactPhone контактный телефон
     * @param deliveryTime срок поставки в днях
     */
    public Supplier(Furniture furniture, String supplierName, String contactPhone, Integer deliveryTime) {
        this.furniture = furniture;
        this.supplierName = supplierName;
        this.contactPhone = contactPhone;
        this.deliveryTime = deliveryTime;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Furniture getFurniture() {
        return furniture;
    }
    public void setFurniture(Furniture furniture) {
        this.furniture = furniture;
    }
    public String getSupplierName() {
        return supplierName;
    }
    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }
    public String getContactPhone() {
        return contactPhone;
    }
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
    public Integer getDeliveryTime() {
        return deliveryTime;
    }
    public void setDeliveryTime(Integer deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    @Override
    public String toString() {
        return "Supplier{" +
                "id=" + id +
                ", furniture=" + (furniture != null ? furniture.getName() : "null") +
                ", supplierName='" + supplierName + '\'' +
                ", contactPhone='" + contactPhone + '\'' +
                ", deliveryTime=" + deliveryTime +
                '}';
    }
}