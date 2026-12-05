package streams.epam;

public class SumOfCurrentAndPreviousKMinus1Elements {
    static void main() {
        int[] arr = {1, 2, 3, 4, 5}; // 0 1 2 3 4
        int k = 3;

        int len = arr.length;

        int[] ansArr = new int[len];

        for(int i = len-1; i >= 0; i--) {
            int sum = getSum(i, arr, k);
            ansArr[i] = sum;
        }

        for (int num : ansArr) {
            System.out.print(num + " ");
        }
    }

    static int getSum(int idx, int[] arr, int k) {
        int sum = 0;

        for(int i = 0; i < k; i++) {
            int index = idx - i;

            if(index < 0) {
                return sum;
            }

            int val = arr[index];
            sum += val;
        }

        return sum;
    }
}
