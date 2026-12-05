import java.util.*;

public class ArrayPermutation {

    public static List<List<Integer>> permutations(int[] arr) {

        List<List<Integer>> result = new ArrayList<>();

        solve(arr, 0, result);

        return result;
    }

    public static void solve(int[] arr, int index,
                             List<List<Integer>> result) {

        // Base case
        if (index == arr.length) {

            List<Integer> temp = new ArrayList<>();

            for (int num : arr) {
                temp.add(num);
            }

            result.add(temp);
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

    public static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public static void main(String[] args) {

        int[] arr = {1, 2, 3, 4};

        List<List<Integer>> result = permutations(arr);

        System.out.println(result);
    }
}
