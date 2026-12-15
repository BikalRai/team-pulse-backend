package rai.nexus.team_pulse.modules.email.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rai.nexus.team_pulse.modules.email.entity.EmailVerificationToken;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {

    Optional<EmailVerificationToken> findByTokenHashed(String token);

    List<EmailVerificationToken> findByUserId(UUID userId);
}
