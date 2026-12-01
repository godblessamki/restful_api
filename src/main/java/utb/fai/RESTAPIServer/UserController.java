package utb.fai.RESTAPIServer;

import java.util.List;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.ExampleMatcher.GenericPropertyMatchers;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoints for user management.
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository repository;

    public UserController(UserRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<MyUser> getAllUsers() {
        return repository.findAll(Sort.by("id"));
    }

    /**
     * Filters users by partial match. Omitted parameters are ignored.
     * Name and email are case insensitive, phone number is case sensitive.
     */
    @GetMapping("/search")
    public List<MyUser> searchUsers(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phoneNumber) {
        MyUser probe = new MyUser(name, email, phoneNumber);
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withMatcher("name", GenericPropertyMatchers.contains().ignoreCase())
                .withMatcher("email", GenericPropertyMatchers.contains().ignoreCase())
                .withMatcher("phoneNumber", GenericPropertyMatchers.contains().caseSensitive());
        return repository.findAll(Example.of(probe, matcher), Sort.by("id"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MyUser> getUserById(@PathVariable Long id) {
        return ResponseEntity.of(repository.findById(id));
    }

    @PostMapping
    public ResponseEntity<MyUser> createUser(@RequestBody MyUser user) {
        if (!user.isUserDataValid()) {
            return ResponseEntity.badRequest().build();
        }
        // The ID is always assigned by the server.
        user.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MyUser> updateUser(@PathVariable Long id, @RequestBody MyUser user) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (!user.isUserDataValid()) {
            return ResponseEntity.badRequest().build();
        }
        user.setId(id);
        return ResponseEntity.ok(repository.save(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MyUser> deleteUser(@PathVariable Long id) {
        return repository.findById(id)
                .map(user -> {
                    repository.delete(user);
                    return ResponseEntity.ok(user);
                })
                // The assignment requires 400 (not 404) for any failed delete.
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @DeleteMapping
    public List<MyUser> deleteAllUsers() {
        repository.deleteAll();
        return List.of();
    }
}
