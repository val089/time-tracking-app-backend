package com.timetracking.dto;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleDTO implements Serializable {
    
    private Integer id;
    private String name;
    
    public RoleDTO(String name) {
        this.name = name;
    }
}
