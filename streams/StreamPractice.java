package streams;

import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class StreamPractice {
    static void main() {

        List<Integer> list = Arrays.asList(2, 0, 9, 8, 11, -9, 0, 8, 11);

        OptionalInt min = list.stream()
                .mapToInt(n -> n)
                .min(); // min(), max(), average(), etc
        System.out.println(min.getAsInt());

        System.out.print("Given list: ");
        list.forEach(item -> System.out.print(item + " "));

        System.out.print("\n1. Largest: ");
        int maxi = list.stream()
                .mapToInt(Integer::intValue)
                .max()
                .orElse(-1);
        System.out.println(maxi);


        System.out.print("3. Smallest: ");
        int mini = list.stream()
                .mapToInt(Integer::intValue)
                .min()
                .orElse(-1);
        System.out.println(mini);


        System.out.print("4. Second largest: ");
        Integer secondLargest = list.stream()
                .distinct()
                .sorted(Collections.reverseOrder())
                .skip(1)
                .findFirst()
                .orElse(-1);
        System.out.println(secondLargest);

        System.out.print("5. Third smallest: ");
        Integer thirdSmallest = list.stream()
                .distinct()
                .sorted(Integer::compareTo)
                .skip(2)
                .findFirst()
                .orElse(-1);
        System.out.println(thirdSmallest);


        System.out.print("6. Count of even numbers: ");
        long evenNumCount = list.stream()
                .filter(num -> num % 2 == 0)
                .count();
        System.out.println(evenNumCount);

        System.out.print("8. Even numbers saving/storing in a variable: ");
        List<Integer> evenNumList = list.stream()
                .filter(num -> num % 2 == 0)
                .toList();
        System.out.println(evenNumList);

        System.out.print("9. Even numbers in ascending order: ");
        List<Integer> ascSortedEvenNumList = list.stream()
                .filter(num -> num % 2 == 0)
                .sorted(Integer::compareTo)
                .toList();
        System.out.println(ascSortedEvenNumList);

        System.out.print("10. Even numbers in descending order: ");
        List<Integer> descSortedEvenNumList = list.stream()
                .filter(num -> num % 2 == 0)
                .sorted(Collections.reverseOrder())
                .toList();
        System.out.println(descSortedEvenNumList);

        List<String> words = Arrays.asList("appleeeeeeeeeeeeeeeee", "banana", "kiwi", "strawberry", "mango");

        System.out.print("14. Find longest string by length: ");
        String longestStringByLength = words.stream()
                .max((s1, s2) -> s1.length() - s2.length())
                .orElse("");
        System.out.println(longestStringByLength);

        System.out.print("15. Find longest string lexicographically: ");
        String longestStringLexicographically = words.stream()
                .max(String::compareTo)
                .orElse("");
        System.out.println(longestStringLexicographically);


        System.out.println("16. Group Elements by Even and Odd");
        Map<Boolean, List<Integer>> groupedByEvenOdd = list.stream()
                .collect(Collectors.partitioningBy(num -> num % 2 == 0));
        System.out.println("\tEven numbers: " + groupedByEvenOdd.get(true));
        System.out.println("\tOdd numbers: " + groupedByEvenOdd.get(false));

        System.out.print("17. Concatenate Strings with a Delimiter: ");
        String concatenatedString = words.stream()
                .collect(Collectors.joining(", "));
        System.out.println(concatenatedString);

        String input = "hello world";

        System.out.print("18. Count Distinct Characters in a String: ");
        long distinctCharacterCount = input.chars()
                .distinct()
                .count();
        System.out.println(distinctCharacterCount);

        System.out.print("19. Remove duplicates: ");
        String uniqueString = input.chars()
                .distinct()
                .mapToObj(ch -> (char) ch)
                .map(String::valueOf)
                .collect(Collectors.joining());
        System.out.println(uniqueString);

        System.out.print("20. Find the First Non-Repeating Character in a String: ");
        Character firstNonRepeatingCharacter = input.chars()
                .mapToObj(ch -> (char) ch)
                .collect(Collectors.groupingBy(ch -> ch, LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(kv -> kv.getValue() == 1)
                .findFirst()
                .map(Map.Entry::getKey)
                .orElse(null);
        System.out.println(firstNonRepeatingCharacter);

        List<String> fruits = Arrays.asList("apple", "banana", "apple", "orange", "banana", "apple");

        System.out.print("21. Create a Map of Word Frequencies: ");
        Map<String, Long> wordFreq = fruits.stream()
                .collect(Collectors.groupingBy(f -> f, Collectors.counting()));
        System.out.println(wordFreq);

        String str1 = "hello how are you doing";

        System.out.print("22. Count frequency of each characters in a string and also maintain the insertion order: ");
        LinkedHashMap<Character, Long> characterFreq = str1.chars()
                .mapToObj(ch -> (char) ch)
                .collect(Collectors.groupingBy(ch -> ch, LinkedHashMap::new, Collectors.counting()));
        System.out.println(characterFreq);

        List<String> input1 = List.of("abc", "aabb", "defg", "xyzx", "mnop");

        System.out.print("23. Given a list of strings, find all the string that contains all unique characters: ");
        List<String> list1 = input1.stream()
                .filter(str -> str.length() == str.chars().distinct().count())
                .toList();
        System.out.println(list1);

        List<Integer> ls = Arrays.asList(1,3,2,5,8,8,2,2,5,4,7);

        System.out.print("24. Find duplicates: ");
        Set<Integer> hs = new HashSet<>();

        List<Integer> duplicates = ls.stream()
                .filter(num -> !hs.add(num))
                .distinct()
                .toList();
        System.out.println(duplicates); // [8, 2, 5]

        List<Object> objectList = Arrays.asList(1, -9, null, "", " ", "     ", "saurabh");

        System.out.print("25. Remove: null, empty string \"\", blank strings like \" \" or \"     \": ");
        List<Object> result = objectList.stream()
                .filter(Objects::nonNull)
                .filter(obj -> !(obj instanceof String) || !(((String) obj).isBlank()))
                .toList();
        System.out.println(result);

        List<Object> emails = Arrays.asList(88, "yoyo", "saurabh@gmail.com", "joy.com", "Roy12@yahoo.com", "", " ", "   ", null);
        System.out.print("26. Valid emails: ");
        List<String> validEmails = emails.stream()
                .filter(Objects::nonNull)
                .filter(obj -> (obj instanceof String) && !(((String) obj).isBlank()))
                .map(String::valueOf)
                .filter(str -> str.contains("@gmail.com") || str.contains("@yahoo.com"))
                .toList();
        System.out.println(validEmails);

        System.out.print("27. Count frequency & sort by frequency of character in a string and also maintain the insertion order: ");
        // Sort the map based on frequency (value) using sorted() and then collect into a LinkedHashMap to maintain insertion order.
        // String str1 = "hello how are you doing";
        LinkedHashMap<Character, Long> sortedMap = str1.chars()
                .mapToObj(ch -> (char) ch)
                .collect(Collectors.groupingBy(ch -> ch, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Character, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldV, newV) -> oldV,
                        LinkedHashMap::new
                ));
        System.out.println(sortedMap);
    }
}
