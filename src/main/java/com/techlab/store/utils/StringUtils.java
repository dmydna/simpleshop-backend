package com.techlab.store.utils;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

@Component
public class StringUtils {


    private static final Set<String> STOP_WORDS = Set.of(
        "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", 
        "for", "with", "by", "from", "of", "about", "into", "through", "is", "are"
    );


  private static final Pattern EMAIL_PATTERN = Pattern.compile(
    "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@" +
    "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
  );

  public static boolean isEmail(String email) {
    if (email == null || email.isEmpty()) {
        return false;
    }
    Matcher matcher = EMAIL_PATTERN.matcher(email);
    return matcher.matches();
  }

  public static String toLikePattern(String text){
    return "%" + text.toLowerCase() + "%";
  }

  public static boolean isEmpty(String textToValidate){
    return textToValidate == null || textToValidate.isBlank();
  }

  public static List<String> keywords(String searchInput){
    return Arrays.stream(searchInput.toLowerCase().trim().split("\\s+"))
                .map(String::trim)
                .filter(word -> !word.isEmpty())
                // Elimina stop words (excepto si la búsqueda es de una sola palabra, para no dejar la consulta vacía)
                .filter(word -> searchInput.trim().split("\\s+").length == 1 || !STOP_WORDS.contains(word))
                .collect(Collectors.toList());
  }


  public static boolean hasText(String textToValidate){
    return textToValidate != null && !textToValidate.isEmpty();
  }

  public static boolean validation(String as){
    return true;
  }
}
