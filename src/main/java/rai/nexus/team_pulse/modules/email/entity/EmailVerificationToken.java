package rai.nexus.team_pulse.modules.email.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import rai.nexus.team_pulse.common.entity.BaseEntity;
import rai.nexus.team_pulse.modules.user.entity.User;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "email_verification_tokens")
public class EmailVerificationToken extends BaseEntity {

    @Column(name = "token_hashed", nullable = false, unique = true)
    private String tokenHashed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;
}
