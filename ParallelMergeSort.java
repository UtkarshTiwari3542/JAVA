import java.util.Arrays;

public class ParallelMergeSort {

    public static void parallelMergeSort(int[] arr, int threads) {
        if (threads <= 1) {
            mergeSort(arr, 0, arr.length - 1);
            return;
        }
        int mid = arr.length / 2;

        int[] left = Arrays.copyOfRange(arr, 0, mid);
        int[] right = Arrays.copyOfRange(arr, mid, arr.length);

        Thread leftSorter = new Thread(() -> parallelMergeSort(left, threads / 2));
        Thread rightSorter = new Thread(() -> parallelMergeSort(right, threads / 2));

        leftSorter.start();
        rightSorter.start();

        try {
            leftSorter.join();
            rightSorter.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        merge(left, right, arr);
    }

    private static void mergeSort(int[] arr, int left, int right) {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(arr, left, mid);
            mergeSort(arr, mid + 1, right);
            merge(Arrays.copyOfRange(arr, left, mid + 1),
                  Arrays.copyOfRange(arr, mid + 1, right + 1),
                  arr, left);
        }
    }

    private static void merge(int[] left, int[] right, int[] result) {
        merge(left, right, result, 0);
    }

    private static void merge(int[] left, int[] right, int[] result, int startIndex) {
        int i = 0, j = 0, k = startIndex;
        while (i < left.length && j < right.length) {
            if (left[i] <= right[j]) {
                result[k++] = left[i++];
            } else {
                result[k++] = right[j++];
            }
        }
        while (i < left.length) result[k++] = left[i++];
        while (j < right.length) result[k++] = right[j++];
    }

    public static void main(String[] args) {
        int[] arr = {9, 3, 1, 5, 13, 12, 10, 2};
        System.out.println("Original: " + Arrays.toString(arr));

        parallelMergeSort(arr, 4);

        System.out.println("Sorted: " + Arrays.toString(arr));
    }
}
