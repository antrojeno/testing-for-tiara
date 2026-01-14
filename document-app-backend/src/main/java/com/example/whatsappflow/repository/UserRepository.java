package com.example.whatsappflow.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.whatsappflow.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    User findByEmail(String email);

    List<User> findByClientIdOrderByUserIdDesc(Long clientId);

    boolean existsByEmailAndActiveAndUserIdNot(String email, Integer active, Integer userId);
    boolean existsByPhoneAndActiveAndUserIdNot(String phone, Integer active, Integer userId);

    Optional<User> findByEmailAndActive(String email, Integer active);
    Optional<User> findByPhoneAndActive(String phone, Integer active);

    Optional<User> findByUserId(Integer userId);

    Collection<User> findByClientIdAndActiveOrderByUserIdDesc(Long clientId, Integer active);
    
}
