package raceliga.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import raceliga.models.entities.Role;
import raceliga.models.enums.UserRoles;

import java.util.Optional;
import java.util.UUID;

public interface UserRoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findRoleByName(UserRoles role);
}
