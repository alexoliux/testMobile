package com.example.bankcards.repository;

import com.example.bankcards.dto.request.CardSearchCriteria;
import com.example.bankcards.entity.Card;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;

public final class CardSpecifications {

    private CardSpecifications() {
    }

    public static Specification<Card> withCriteria(CardSearchCriteria criteria) {
        return (root, query, cb) -> {
            if (!Long.class.equals(query.getResultType()) && !long.class.equals(query.getResultType())) {
                root.fetch("owner", JoinType.LEFT);
                query.distinct(true);
            }
            List<Predicate> predicates = new ArrayList<>();
            if (criteria.getOwnerId() != null) {
                predicates.add(cb.equal(root.get("owner").get("id"), criteria.getOwnerId()));
            }
            if (criteria.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
            }
            if (criteria.getBlockRequested() != null) {
                predicates.add(cb.equal(root.get("blockRequested"), criteria.getBlockRequested()));
            }
            if (criteria.getQuery() != null && !criteria.getQuery().isBlank()) {
                String likeValue = "%" + criteria.getQuery().trim().toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("lastFour")), likeValue),
                    cb.like(cb.lower(root.get("owner").get("fullName")), likeValue)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
