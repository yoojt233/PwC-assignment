package com.pwc.assignment.repository;

import com.pwc.assignment.domain.UserEntity;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends CrudRepository<UserEntity, Long> {
    UserEntity findByUserId(String userId);

    List<UserEntity> findByUserIdIn(List<String> userIds);
}
