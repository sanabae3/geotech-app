// src/main/java/com/lab/Geotech/dto/UserProfile.java
package com.lab.Geotech.dto;

import com.lab.Geotech.constant.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfile {
    private String firstName;
    private String lastName;
    private String email;
    private String contactNumber;
    private Role role;
}