package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.constraints.*;

import java.util.List;

// Fields left out of the request (or sent as null) are not changed.
public class ProductPatchRequest {

    @Pattern(regexp = "(?s).*\\S.*", message = "Product name must not be blank")
    @Size(max = 100, message = "Product name must not exceed 100 characters")
    private String name;

    @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank")
    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    private String description;

    private List<@NotBlank(message = "Tag must not be blank") @Size(max = 255) String> tags;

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
}
