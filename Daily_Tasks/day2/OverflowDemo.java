public class OverflowDemo {

    public static void main(String[] args) {

        int maxInt = Integer.MAX_VALUE;
        int overflowed = maxInt + 1;
        long safeResult = (long) maxInt + 1;

        System.out.println("Maximum int value: " + maxInt);
        System.out.println("After int overflow: " + overflowed);
        System.out.println("Safe long result: " + safeResult);
    }
}
