package top.mengbaihe.langchainlearning.service;

import top.mengbaihe.langchainlearning.entity.User;
import top.mengbaihe.langchainlearning.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserCredentialLookup credentialLookup;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository, UserCredentialLookup credentialLookup) {
        this.userRepository = userRepository;
        this.credentialLookup = credentialLookup;
    }

    public User register(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("密码长度至少 6 位");
        }
        String name = username.trim();
        if (userRepository.existsByUsername(name)) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = new User(name, passwordEncoder.encode(password));
        User saved = userRepository.save(user);
        credentialLookup.evict(name);
        return saved;
    }

    public User login(String username, String password) {
        String name = username == null ? "" : username.trim();
        CachedUserCredential credential = credentialLookup.find(name);
        if (credential == null || !passwordEncoder.matches(password == null ? "" : password, credential.passwordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        User user = new User();
        user.setId(credential.id());
        user.setUsername(credential.username());
        return user;
    }

    public User getById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
}
