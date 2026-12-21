package edu.sst.independentmakersmarketplace.dto;

import edu.sst.independentmakersmarketplace.entity.SellerProfile;

import java.util.ArrayList;
import java.util.List;

public class SellerProfileResponse {

    private Long id;
    private String shopName;
    private String email;
    private String description;
    private List<String> tags;

    public static SellerProfileResponse from(SellerProfile profile) {
        SellerProfileResponse response = new SellerProfileResponse();
        response.setId(profile.getId());
        response.setShopName(profile.getShopName());
        response.setEmail(profile.getEmail());
        response.setDescription(profile.getDescription());
        response.setTags(new ArrayList<>(profile.getTags()));
        return response;
    }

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
