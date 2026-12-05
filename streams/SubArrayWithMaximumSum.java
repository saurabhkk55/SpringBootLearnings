package streams;

class Solution {
    public int[] findSubArrayWithMaximumSum(int[] arr) {

        int len = arr.length;
        int sum = 0, maxSum = Integer.MIN_VALUE, tempStart = 0, start = 0, end = 0;

        for(int i=0; i<len; i++) {
            sum += arr[i];

            if(sum > maxSum) {
                maxSum = sum;
                start = tempStart;
                end = i;
            }

            if(sum < 0) {
                sum = 0;
                tempStart = i + 1;
            }
        }

        return new int[]{start, end};
    }
}

public class SubArrayWithMaximumSum {
    static void main() {
        int[] arr = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        Solution obj = new Solution();
        int[] ans = obj.findSubArrayWithMaximumSum(arr);

        System.out.println(ans[0]);
        System.out.println(ans[1]);
    }


}
