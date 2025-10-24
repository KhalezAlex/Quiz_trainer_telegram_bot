package org.klozevitz.entity.user;

import lombok.*;
import org.klozevitz.entity.BaseEntity;

import javax.persistence.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "admin")
public class Admin extends BaseEntity {
    @Column(name = "current_view")
    private String currentView;
    @OneToOne
    @JoinColumn(name = "app_user", referencedColumnName = "telegram_user_id")
    private AppUser appUser;
}
