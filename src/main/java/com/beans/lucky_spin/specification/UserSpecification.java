package com.beans.lucky_spin.specification;

import com.beans.lucky_spin.dto.request.user.UserFilterRequest;
import com.beans.lucky_spin.model.User;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {


    public static Specification<User> filterUsers (UserFilterRequest filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
                String keyword = "%" + filter.getKeyword().toLowerCase() + "%";
                Predicate usernamePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("username")), keyword);
                Predicate emailPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("email")), keyword);

                predicates.add(criteriaBuilder.or(usernamePredicate, emailPredicate));
            }

            if (filter.getRole() != null && !filter.getRole().isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("role"), filter.getRole().toLowerCase()));
            }
            if (filter.getIsActive() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), filter.getIsActive()));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}