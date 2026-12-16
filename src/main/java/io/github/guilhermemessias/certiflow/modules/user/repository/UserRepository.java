package io.github.guilhermemessias.certiflow.modules.user.repository;

import io.github.guilhermemessias.certiflow.modules.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    List<UserEntity> findByEmail(String email);
}
