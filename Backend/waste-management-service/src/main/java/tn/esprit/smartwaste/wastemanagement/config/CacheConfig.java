package tn.esprit.smartwaste.wastemanagement.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

/**
 * Active le cache Caffeine (réglages dans application.properties).
 * Les données du moteur de tri sont lues très souvent et modifiées rarement :
 * on les garde en mémoire, et on vide le cache à chaque modification (@CacheEvict).
 */
@Configuration
@EnableCaching
public class CacheConfig {
}
