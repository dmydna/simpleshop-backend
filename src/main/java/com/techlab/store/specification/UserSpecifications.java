package com.techlab.store.specification;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.techlab.store.entity.User;
import com.techlab.store.enums.UserStatus;
import com.techlab.store.utils.StringUtils;

import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;


public class UserSpecifications {

    public static Specification<User> isNotDeleted() {
        return (root, query, cb) -> cb.isNull(root.get("deletedAt"));
    }


    public static Specification<User> hasClientName(String clientname) {
        return (root, query, builder) -> {
            // 1. Si el título es nulo o está vacío, no filtramos nada
            if (!StringUtils.hasText(clientname)) {return null;}
            // 2. Creamos el patrón de búsqueda: %texto%
            String pattern = "%" + clientname.toLowerCase() + "%";
            Path<String> clientName = root.join("client").get("firstName");
            return builder.like(builder.lower(clientName), pattern);
        };
    }


    public static Specification<User> hasClientLastName(String clientname) {
        return (root, query, builder) -> {
            // 1. Si el título es nulo o está vacío, no filtramos nada
            if (!StringUtils.hasText(clientname)) {return null;}
            // 2. Creamos el patrón de búsqueda: %texto%
            String pattern = "%" + clientname.toLowerCase() + "%";
            Path<String> clientLastName = root.join("client").get("lastName");
            return builder.like(builder.lower(clientLastName), pattern);
        };
    }


    public static Specification<User> hasClientFullName(String clientname){
        return (root, query, builder) -> {
            if (!StringUtils.hasText(clientname)) {return null;}

            String pattern = "%" + clientname.trim().toLowerCase() + "%";

            Path<String> firstName = root.join("client").get("firstName");
            Path<String> lastName = root.join("client").get("lastName");

            Predicate matchFirstName = builder.like(builder.lower(firstName), pattern);
            Predicate matchLastName = builder.like(builder.lower(lastName), pattern);
            return builder.or(matchFirstName, matchLastName);
        };
    }

    public static Specification<User> hasUsername(String username) {
        return (root, query, builder) -> {
            if (!StringUtils.hasText(username)) {return null;}
            String pattern = "%" + username.toLowerCase() + "%";
            Path<String> usernamePath = root.get("username"); // User.username
            return builder.like(builder.lower(usernamePath), pattern);
        };
    }

    public static Specification<User> hasEmail(String email) {
        return (root, query, builder) -> {
            if (!StringUtils.hasText(email)) {return null;}
            String pattern = "%" + email.toLowerCase() + "%";
            Path<String> emailPath = root.get("email"); // User.username
            return builder.like(builder.lower(emailPath), pattern);
        };
    }

    public static Specification<User> hasStatus(UserStatus status) {
        return (root, query, cb) -> {
            if (status == null) return null;
            // Unimos Listing con Product y filtramos por categoría
            return cb.equal(root.get("status"), status);
        };
    }


    // busqueda avanzada
    public static Specification<User> searchBy(
        String query,String type
    ){
        Specification<User> output = null;
        switch(type){
            case "mail": output = hasEmail(query); break;
            case "username": output = hasUsername(query); break;
            case "lastName": output = hasClientLastName(query); break;
            case "firstName": output = hasClientName(query); break;
            case "clientname": output = hasClientFullName(query); break;
            default: return hasKeyword(query);
        }
        return output;
    }

    public static Specification<User> hasKeyword(
        String entry
    ){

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
                Predicate usernameLike = cb.like(cb.lower(root.get("username")), pattern);
                wordPredicates.add(usernameLike);
            }

            if(wordPredicates.isEmpty()){
                return null;
            }

            return cb.and(wordPredicates.toArray( new Predicate[0] ));
        };
    }



}
