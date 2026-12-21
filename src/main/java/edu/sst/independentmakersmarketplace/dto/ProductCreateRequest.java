package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.*;

import java.util.List;

public class ProductCreateRequest {

    @NotBlank(message = "Product name is required and must not be blank")
    @Size(max = 100, message = "Product name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Description is required and must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    @NotNull(message = "Tags are required")
    private List<@NotBlank(message = "Tag must not be blank") @Size(max = 255) String> tags;

    @NotNull(message = "Owner ID is required")
    private Long ownerId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
