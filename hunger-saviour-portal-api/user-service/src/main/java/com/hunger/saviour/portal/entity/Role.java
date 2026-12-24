package com.hunger.saviour.portal.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name="roles")
@Setter
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "role_name", unique = true)
    private String roleName;
    public Role(String roleName){
        this.roleName = roleName;
    }
}
