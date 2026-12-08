package br.com.oluaProject.NewProject.repository;

import br.com.oluaProject.NewProject.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    public Optional<AppUser> findByUsername(String username);
}
