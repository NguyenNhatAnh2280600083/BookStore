package fit.hutech.NguyenNhatAnh.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.ToString;

@Data
@Entity
@Table(name = "book")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", length = 1000)
    @NotEmpty(message = "Title must not be empty")
    @Size(max = 1000, min = 1, message = "Title must be less than 1000 characters")
    private String title;

    @Column(name = "author")
    @NotEmpty(message = "Author must not be empty")
    private String author;

    @Column(name = "price")
    @NotNull(message = "Price is required")
    @Min(value = 1, message = "Price must be greater than 0")
    private Double price;

    @Column(name = "quantity")
    @Min(value = 0, message = "Quantity must be at least 0")
    private Integer quantity = 0;

    @Column(name = "image")
    private String image;

    @ManyToOne
    @JoinColumn(name = "category_id")
    @ToString.Exclude
    // @NotNull(message = "Category is required")  <--- XÃ“A DÃ’NG NÃ€Y ÄI
    private Category category;
}
