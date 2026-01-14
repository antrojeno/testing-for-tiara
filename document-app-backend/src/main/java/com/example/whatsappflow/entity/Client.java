package com.example.whatsappflow.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "client")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "client_Id")
    private Long clientId;

    @Column(name = "client_name", nullable = false, length = 50)
    private String clientName;

    @Column(name = "client_phone", nullable = false, length = 15)
    private String clientPhone;

    @Column(name = "created_date", columnDefinition = "DATETIME")
    private LocalDateTime createdDate;
}