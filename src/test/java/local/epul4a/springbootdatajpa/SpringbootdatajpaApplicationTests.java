package local.epul4a.springbootdatajpa;

import local.epul4a.springbootdatajpa.model.User;
import local.epul4a.springbootdatajpa.repository.UserRepository;
import local.epul4a.springbootdatajpa.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class SpringbootdatajpaApplicationTests {
    @Autowired
    private UserRepository repository;

    @Autowired
    private UserService service;

    @Test
    void savedUserCanBeFoundByUsername() {
        User saved = service.saveUser(new User("ada", "ada@example.com"));

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findByUsername("ada")).get().extracting(User::getEmail)
                .isEqualTo("ada@example.com");
    }

    @Test
    void emailExistenceCheckIgnoresCase() {
        service.saveUser(new User("alan", "alan@example.com"));

        assertThat(service.emailExists("ALAN@EXAMPLE.COM")).isTrue();
    }

    @Test
    void searchReturnsMatchingUsersSortedByUsername() {
        service.saveUser(new User("zoe", "zoe@example.com"));
        service.saveUser(new User("ada", "ada@example.com"));
        service.saveUser(new User("alan", "alan@example.net"));

        assertThat(service.searchByEmail("EXAMPLE.COM")).extracting(User::getUsername)
                .containsExactly("ada", "zoe");
    }

    @Test
    void queryReturnsOnlyTheRequestedPage() {
        service.saveUser(new User("zoe", "zoe@example.com"));
        service.saveUser(new User("ada", "ada@example.com"));

        assertThat(service.getUsers(PageRequest.of(1, 1, Sort.by("username"))).getContent())
                .extracting(User::getUsername).containsExactly("zoe");
    }

    @Test
    void theDatabaseRejectsDuplicateEmails() {
        service.saveUser(new User("ada", "ada@example.com"));

        assertThatThrownBy(() -> service.saveUser(new User("other", "ada@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
