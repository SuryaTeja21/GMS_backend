package com.gms.backend.inventory.purchaseorders.Entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity(name = "InventoryPurchaseordersPurchaseOrderItemEntity")
@Table(name = "purchase_order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseOrderItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrderEntity purchaseOrder;

    @Column( nullable = false)
    private Long itemId;

    @Column( nullable = false)
    private Integer quantity;

    @Column( nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column( nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "quantity_ordered", nullable = false)
    private Integer quantityOrdered;

    @Column(name = "unit_cost", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitCost;

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
        this.quantityOrdered = quantity;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        this.unitCost = unitPrice;
    }

    @PrePersist
    @PreUpdate
    public void syncFields() {
        this.quantityOrdered = this.quantity;
        this.unitCost = this.unitPrice;
    }
}