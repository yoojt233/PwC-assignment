package com.pwc.assignment.repository.spec;

import com.pwc.assignment.domain.SharedToDoEntity;
import com.pwc.assignment.domain.TagEntity;
import com.pwc.assignment.domain.ToDoEntity;
import com.pwc.assignment.domain.UserEntity;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class ToDoSpecification {

    // mine, shared
    public static Specification<ToDoEntity> ownedByMe(UserEntity user) {
        return (r, q, c) -> c.equal(r.get("owner"), user);
    }

    public static Specification<ToDoEntity> sharedWith(UserEntity user) {
        return (r, q, c) -> {
            Join<ToDoEntity, SharedToDoEntity> sharedJoin = r.join("shared", JoinType.LEFT);

            return c.equal(sharedJoin.get("user"), user);
        };
    }

    public static Specification<ToDoEntity> getBoundary(UserEntity user) {
        return (r, q, c) -> {
            Predicate res = c.or(
                    ownedByMe(user).toPredicate(r, q, c),
                    sharedWith(user).toPredicate(r, q, c)
            );

            assert q != null;
            q.distinct(true);

            return res;
        };
    }

    // user, completed, tags filtering
    public static Specification<ToDoEntity> ownedByUserId(String userId) {
        return (r, q, c) -> {
            Join<ToDoEntity, UserEntity> ownerJoin = r.join("owner", JoinType.INNER);

            return c.equal(ownerJoin.get("userId"), userId);
        };
    }

    public static Specification<ToDoEntity> isCompleted(Boolean completed) {
        return (root, query, cb) -> cb.equal(root.get("completed"), completed);
    }

    public static Specification<ToDoEntity> hasTags(List<String> tagNames) {
        return (r, q, c) -> {
            Join<ToDoEntity, TagEntity> tagJoin = r.join("tags", JoinType.INNER);

            return tagJoin.get("name").in(tagNames);
        };
    }
}
