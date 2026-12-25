package com.edumanage.user.repository;

import com.edumanage.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByIdAndSchoolId(UUID id, UUID schoolId);

    List<User> findAllBySchoolIdOrderByFullNameAsc(UUID schoolId);

    boolean existsByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    long countBySchoolId(UUID schoolId);
}