import java.util.*;

public class StringPermutation {

    public static List<String> permutations(String str) {

        List<String> result = new ArrayList<>();

        char[] arr = str.toCharArray();

        solve(arr, 0, result);

        return result;
    }

    public static void solve(char[] arr, int index,
                             List<String> result) {

        // Base case
        if (index == arr.length) {
            result.add(new String(arr));
            return;
        }

        for (int i = index; i < arr.length; i++) {

            // Swap
            swap(arr, index, i);

            // Recursion
            solve(arr, index + 1, result);

            // Backtracking
            swap(arr, index, i);
        }
    }

    public static void swap(char[] arr, int i, int j) {
        char temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public static void main(String[] args) {

        String str = "ABC";

        List<String> result = permutations(str);

        System.out.println(result);
    }
}
