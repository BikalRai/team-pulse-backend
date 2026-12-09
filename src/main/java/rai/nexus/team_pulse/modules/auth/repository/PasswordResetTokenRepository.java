package rai.nexus.team_pulse.modules.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rai.nexus.team_pulse.modules.auth.entity.PasswordResetToken;
import rai.nexus.team_pulse.modules.user.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByTokenHashed(String token);

    PasswordResetToken findByUser(User user);

    List<PasswordResetToken> findAllByUserAndConsumedAtIsNull(User user);
}
