package streams.epam;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static java.util.Arrays.asList;

public class StreamQuestions {
    static void main() {
        String s = "Java SpringBoot Microservices React SQL";

        String[] inputStr = s.split(" ");

        Arrays.stream(inputStr)
                .sorted((str1, str2) -> str2.length() - str1.length())
                .skip(1)
                .findFirst()
                .map(String::length)
                .ifPresent(System.out::println);

        List<String> list = asList("10", "abc", "25", "3.5", "-40", "50");

        List<Integer> list1 = list.stream()
                .filter(Objects::nonNull)
                .filter(str -> {

                    try {
                        int i = Integer.parseInt(str);
                        return true;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })
                .map(Integer::valueOf)
                .toList();

        System.out.println(list1);

        List<String> words = asList("apple", "ant", "banana", "ball", "cat", "car");

        Map<Character, List<String>> collect = words.stream()
                .collect(Collectors.groupingBy(strInp -> strInp.charAt(0)));

        System.out.println(collect);

        // ---

        String sentence = "java spring boot developer";
        String[] splitSentence = sentence.split("\\s+");
        String collect1 = Arrays.stream(splitSentence)
                .map(str -> {

                    char upperCase = Character.toUpperCase(str.charAt(0));
                    return String.valueOf(upperCase) + str.substring(1);
                })
                .collect(Collectors.joining("", "#", ""));

        System.out.println(collect1);

        // ---

        List<String> input = Arrays.asList("madam", "java", "level", "hello", "radar");

        List<String> list2 = input.stream()
                .filter(str -> {
                    boolean isPalin = IntStream.rangeClosed(0, (str.length() / 2) - 1)
                            .allMatch(idx -> str.charAt(idx) == str.charAt(str.length() - 1 - idx));
                    return isPalin;
                })
                .toList();
        System.out.println(list2);

        // ---

        char[] charArr = {'H', 'E', 'L', 'L', 'O'};

        int len = (charArr.length / 2) - 1;

        char c = charArr[0];

        for(int idx = 0; idx <= len; idx++) {
            charArr[idx] = (char) (charArr[idx] ^ charArr[charArr.length - idx - 1]);
            charArr[charArr.length - idx - 1] = (char) (charArr[idx] ^ charArr[charArr.length - idx - 1]);
            charArr[idx] = (char) (charArr[idx] ^ charArr[charArr.length - idx - 1]);
        }

        System.out.println(String.valueOf(charArr));
    }
}
