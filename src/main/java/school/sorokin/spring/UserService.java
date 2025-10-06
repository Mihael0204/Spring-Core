package school.sorokin.spring;

import java.util.List;
import java.util.Optional;

public interface UserService {
    Optional<User> createUser(String login);
    List<User> getAllUsers();
    Optional<User> findById(Long id);
}
