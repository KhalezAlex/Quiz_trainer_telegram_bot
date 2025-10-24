package org.klozevitz.entity.user;

import com.fasterxml.jackson.databind.JsonNode;
import com.vladmihalcea.hibernate.type.json.JsonBinaryType;
import lombok.*;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.TypeDef;
import org.klozevitz.entity.BaseEntity;
import org.klozevitz.entity.user.util.CurrentTest;

import javax.persistence.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TypeDef(name = "jsonb", typeClass = JsonBinaryType.class)
@Entity
@Table(name = "trainee")
public class Trainee extends BaseEntity {
    @Column(name = "name")
    private String name;
    @Column(name = "current_view")
    private String currentView;
    @Type(type = "jsonb")
    @Column(columnDefinition = "jsonb", name = "current_test")
    private JsonNode currentTest;
    @OneToOne
    @JoinColumn(name = "app_user", referencedColumnName = "telegram_user_id")
    private AppUser appUser;

}
