package at.ac.tuwien.sepr.groupphase.backend.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Article {
    private int id;
    private String title;
    private String description;
    private BigDecimal price;
    private int ownerId; // User ID
    private LocalDateTime createdAt;
}

