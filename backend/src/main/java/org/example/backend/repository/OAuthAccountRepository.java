package org.example.backend.repository;

import org.example.backend.model.OAuthAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OAuthAccountRepository extends JpaRepository<OAuthAccount, Long> {

    Optional<OAuthAccount> findByProviderAndProviderUserId(String provider, String providerUserId);

    Optional<OAuthAccount> findByUserIdAndProvider(Long userId, String provider);

    List<OAuthAccount> findByUserId(Long userId);

    boolean existsByUserIdAndProvider(Long userId, String provider);
}
