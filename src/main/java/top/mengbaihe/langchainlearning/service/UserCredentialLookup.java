package top.mengbaihe.langchainlearning.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import top.mengbaihe.langchainlearning.repository.UserRepository;

@Service
public class UserCredentialLookup {
    private final UserRepository userRepository;

    public UserCredentialLookup(UserRepository userRepository) { this.userRepository = userRepository; }

    @Cacheable(cacheNames = "userCredentials", key = "#username")
    public CachedUserCredential find(String username) {
        return userRepository.findByUsername(username)
                .map(user -> new CachedUserCredential(user.getId(), user.getUsername(), user.getPassword()))
                .orElse(null);
    }

    @CacheEvict(cacheNames = "userCredentials", key = "#username")
    public void evict(String username) { }
}
