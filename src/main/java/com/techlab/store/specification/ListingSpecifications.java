package com.techlab.store.specification;


import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.CollectionUtils;

import com.techlab.store.entity.Listing;
import com.techlab.store.enums.ListingStatus;
import com.techlab.store.utils.StringUtils;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

import jakarta.persistence.criteria.Path;



@RequiredArgsConstructor
public class ListingSpecifications {


    public static Specification<Listing> isNotDeleted() {
        return (root, query, cb) -> cb.isNull(root.get("deletedAt"));
    }


    public static Specification<Listing> hasAvailability(String status){
        return (root, query, cb) -> {
            if (status == null) return null;
            // i.e: "InStock" -> "In Stock"
            String formated = status.replaceAll("(?<!^)([A-Z])", " $1");
            // Unimos Listing con Product y filtramos por categoría
            return cb.equal(root.get("availabilityStatus"), status);
        };
    }


    public static Specification<Listing> hasStatus(ListingStatus status) {
        return (root, query, cb) -> {
            if (status == null) return null;
            // Unimos Listing con Product y filtramos por categoría
            return cb.equal(root.get("status"), status);
        };
    }


    public static Specification<Listing> hasCategory(String category) {
        return (root, query, cb) -> {
            if (category == null) return null;
            // Unimos Listing con Product y filtramos por categoría
            return cb.equal(root.join("product").get("category"), category);
        };
    }


    public static Specification<Listing> hasTags(List<String> tags) {
        return (root, query, cb) -> {
            if (CollectionUtils.isEmpty(tags)) return null;
            // IMPORTANTE: Para colecciones como tags, se requiere un Join
            return root.join("product").join("tags").in(tags);
        };
    }



    public static Specification<Listing> searchBy(
        String query, String type
    ){
        Specification<Listing> output = null;
        switch(type){
            case "brand": output = hasBrand(query); break;
            case "sku": output = hasSku(query); break;
            default: output = hasKeyword(query);
        }
        return output;
    }


    public static Specification<Listing> hasBrand(String brand) {
        return (root, query, builder) -> {
            if (!StringUtils.hasText(brand)) {return null;}
            String pattern = "%" + brand.toLowerCase() + "%";
            Path<String> brandPath = root.join("product").get("brand"); // listing.username
            return builder.like(builder.lower(brandPath), pattern);
        };
    }


    public static Specification<Listing> hasSku(String SKU) {
        return (root, query, builder) -> {
            if (!StringUtils.hasText(SKU)) {return null;}
            String pattern = "%" + SKU.toLowerCase() + "%";
            Path<String> skuPath = root.get("product").get("sku"); // listing.product.sku
            return builder.like(builder.lower(skuPath), pattern);
        };
    }


    public static Specification<Listing> hasKeyword(String entry){
        return (root, query, cb) -> {

            if(!StringUtils.hasText(entry)){
                return null;
            }

            List<String> keywords = StringUtils.keywords(entry);

            if (keywords.isEmpty()) {
                return null;
            }

            List<Predicate> wordPredicates = new ArrayList<>();

            for (String word : keywords){
                if(word.isEmpty()) continue;
                String pattern = "%" + word + "%";
                Predicate titleLike = cb.like(cb.lower(root.get("title")), pattern);
                Predicate descLike  = cb.like(cb.lower(root.get("description")), pattern);

                wordPredicates.add(cb.or(titleLike, descLike));
            }

            if(wordPredicates.isEmpty()){
                return null;
            }

            return cb.and(wordPredicates.toArray( new Predicate[0] ));
        };
    }


    public static Specification<Listing> hasTitle(String title) {
        return (root, query, cb) -> {
            // 1. Si el título es nulo o está vacío, no filtramos nada
            if (!StringUtils.hasText(title)) {
                return null;
            }

            // 2. Creamos el patrón de búsqueda: %texto%
            String pattern = "%" + title.toLowerCase() + "%";

            // 3. Generamos el predicado: lower(title) LIKE %texto%
            return cb.like(cb.lower(root.get("title")), pattern);
        };
    }


    public static Specification<Listing> priceInRange(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (min != null) {
                predicates.add(cb.ge(root.get("price"), min));
            }

            if (max != null) {
                predicates.add(cb.le(root.get("price"), max));
            }

            if (predicates.isEmpty()) {
                return null; // No aplica ningún filtro de precio
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Listing> hasId(Long id) {
        return (root, query, cb) -> {
            if (id == null) return null;
            return cb.equal(root.get("id"), id);
        };
    }
}
