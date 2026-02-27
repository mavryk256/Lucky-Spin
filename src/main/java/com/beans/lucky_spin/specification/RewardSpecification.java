package com.beans.lucky_spin.specification;

import com.beans.lucky_spin.dto.request.reward.RewardFilterRequest;
import com.beans.lucky_spin.model.Reward;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class RewardSpecification {

    public static Specification<Reward> filterRewards(RewardFilterRequest filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
                String keyword = "%" + filter.getKeyword().toLowerCase() + "%";
                Predicate skuPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("sku")), keyword);
                Predicate namePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")), keyword);
                predicates.add(criteriaBuilder.or(skuPredicate, namePredicate));
            }

            if (filter.getTier() != null) {
                predicates.add(criteriaBuilder.equal(root.get("tier"), filter.getTier()));
            }

            if (filter.getIsActive() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isActive"), filter.getIsActive()));
            }

            if (filter.getMinWeight() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(
                        root.get("weight"), filter.getMinWeight()));
            }
            if (filter.getMaxWeight() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(
                        root.get("weight"), filter.getMaxWeight()));
            }


            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}