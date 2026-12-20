package edu.sst.independentmakersmarketplace.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "seller_profiles")
public class SellerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "shop_name",
            nullable = false,
            length = 100)
    private String shopName;

    @Column(name = "email",
            nullable = false,
            unique = true)
    private String email;

    @Column(name = "description",
            nullable = false,
            length = 2000)
    private String description;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "seller_profile_tags",
            joinColumns = @JoinColumn(name = "seller_profile_id"))
    @Column(name = "tag", nullable = false)
    private List<String> tags = new ArrayList<>();

    // Empty constructor required by JPA
    public SellerProfile() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }
}
