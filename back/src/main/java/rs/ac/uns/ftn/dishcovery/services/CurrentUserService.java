package rs.ac.uns.ftn.dishcovery.services;

import java.security.Principal;
import java.util.UUID;
import jakarta.persistence.EntityManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CurrentUserService {
    private final EntityManager entityManager;

    public CurrentUserService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public UUID requireUserId(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to use your pantry");
        }
        return entityManager.createQuery(
                "SELECT u.id FROM User u WHERE u.username = :username", UUID.class)
                .setParameter("username", principal.getName()).getResultStream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Authenticated user was not found"));
    }
}
