package rai.nexus.team_pulse.modules.auth.entity;

import jakarta.persistence.*;
import lombok.*;
import rai.nexus.team_pulse.common.entity.BaseEntity;
import rai.nexus.team_pulse.modules.user.entity.User;

import java.time.Instant;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "token_hashed", nullable = false, unique = true)
    private String tokenHashed;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private Boolean revoked = false;

    public RefreshToken(User user, String tokenHashed, Instant expiresAt) {
        this.user = user;
        this.tokenHashed = tokenHashed;
        this.expiresAt = expiresAt;
    }
}
