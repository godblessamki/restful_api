package utb.fai.RESTAPIServer;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * JPA repository for persisting users.
 */
public interface UserRepository extends JpaRepository<MyUser, Long> {
}
