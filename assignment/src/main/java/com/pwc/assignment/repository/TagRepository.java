package com.pwc.assignment.repository;

import com.pwc.assignment.domain.TagEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Set;

@Repository
public interface TagRepository extends JpaRepository<TagEntity, Long> {
    Set<TagEntity> findByNameIn(Collection<String> names);
}
