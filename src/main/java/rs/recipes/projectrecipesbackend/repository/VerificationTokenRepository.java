package rs.recipes.projectrecipesbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rs.recipes.projectrecipesbackend.domain.User;
import rs.recipes.projectrecipesbackend.domain.VerificationToken;
import rs.recipes.projectrecipesbackend.domain.enums.TokenType;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    VerificationToken findByTokenAndType(String token, TokenType type);

    void deleteByUserAndType(User user, TokenType type);
}
