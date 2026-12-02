package local.epul4a.springbootdatajpa.service;

import local.epul4a.springbootdatajpa.model.User;
import local.epul4a.springbootdatajpa.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Page<User> getUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public List<User> searchByEmail(String email) {
        return userRepository.findByEmailContainingIgnoreCaseOrderByUsernameAsc(email);
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsernameIgnoreCase(username);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmailIgnoreCase(email);
    }

    @Transactional
    public User saveUser(User user) {
        return userRepository.save(user);
    }
}
