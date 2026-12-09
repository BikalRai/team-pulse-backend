package rai.nexus.team_pulse.modules.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import rai.nexus.team_pulse.common.config.exception.ResourceNotFoundException;
import rai.nexus.team_pulse.modules.auth.entity.PasswordResetToken;
import rai.nexus.team_pulse.modules.auth.repository.PasswordResetTokenRepository;

@RequiredArgsConstructor
@Service
public class PasswordResetTokenService {

    private final PasswordResetTokenRepository passwordResetTokenRepository;

    public PasswordResetToken findByToken(String token) {
        return passwordResetTokenRepository.findByTokenHashed(token)
                .orElseThrow(() -> new ResourceNotFoundException("Token not found"));
    }
}
