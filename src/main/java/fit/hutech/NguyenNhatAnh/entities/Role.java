package fit.hutech.NguyenNhatAnh.entities;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(name = "role")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Column(name = "name", length = 50, nullable = false)
    @Size(max = 50, message = "Name must be less than 50 characters")
    private String name;

    @Column(name = "description", length = 250)
    @Size(max = 250, message = "Description must be less than 250 characters")
    private String description;

    @ManyToMany(mappedBy = "roles")
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    private List<User> users;
}
