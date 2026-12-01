package sit.int261.finalexam.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "productlines")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductLine {
    @Id
    @Column(name = "productLine", length = 50)
    private String productLine;

    @Column(name = "textDescription", length = 4000)
    private String textDescription;

    @Column(name = "imageUrl")
    private String imageUrl;

    @JsonIgnore
    @OneToMany(mappedBy = "productLine", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Product> products = new ArrayList<>();
}
