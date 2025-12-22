package com.cdac.freelancer.dto.user;

import jakarta.validation.constraints.NotBlank;

public class AvatarUploadRequest {
    @NotBlank
    private String base64Image;

    public String getBase64Image() {
        return base64Image;
    }

    public void setBase64Image(String base64Image) {
        this.base64Image = base64Image;
    }
}
