package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.*;

import java.util.List;

// Fields left out of the request (or sent as null) are not changed.
public class SellerProfilePatchRequest {

    @Pattern(regexp = "(?s).*\\S.*", message = "Shop name must not be blank")
    @Size(max = 100, message = "Shop name must not exceed 100 characters")
    private String shopName;

    @Pattern(regexp = "(?s).*\\S.*", message = "Email must not be blank")
    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private List<@NotBlank(message = "Tag must not be blank") @Size(max = 255) String> tags;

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
