package it.workflowmanager.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import it.workflowmanager.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

}

