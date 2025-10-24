package org.klozevitz.entity.user;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "app_user")
public class AppUser {
    @Id
    @Column(name = "telegram_user_id")
    private Long telegramUserId;
    @CreationTimestamp
    @Column(name = "first_login_date")
    private LocalDateTime firstLoginDate;
    @Column(name = "username")
    private String username;
    @Column(name = "role")
    private String role;
}
