package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.enums.EmailTokenType;
import rs.ac.uns.ftn.dishcovery.models.EmailToken;
import rs.ac.uns.ftn.dishcovery.models.User;

import java.util.Optional;

public interface EmailTokenRepository extends JpaRepository<EmailToken, Long> {
    Optional<EmailToken> findByTokenHashAndType(String tokenHash, EmailTokenType type);

    void deleteAllByUser(User user);

}
