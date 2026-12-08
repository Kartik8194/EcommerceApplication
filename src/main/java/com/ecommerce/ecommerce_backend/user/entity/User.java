package com.ecommerce.ecommerce_backend.user.entity;

import com.ecommerce.ecommerce_backend.user.enums.UserRole;
import com.ecommerce.ecommerce_backend.user.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@Entity
@Table(name="users")
public class User {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=100)
    private String name;
    @Column(nullable=false, unique=true, length=150)
    private String email;
    @Column(nullable=false, name="password_hash")
    private String passwordHash;
    @Column(length=15)
    private String phone;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private UserRole role = UserRole.CUSTOMER;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "created_at", nullable=false, updatable=false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable=false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate(){
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate(){
        this.updatedAt = Instant.now();
    }
}
