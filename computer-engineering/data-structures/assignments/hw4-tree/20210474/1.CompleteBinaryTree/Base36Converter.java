public class Base36Converter {
    private static final String CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    public static String toBase36(int value) {
        String result = "";
        int temp = value;

        while (temp > 0) {
            int remainder = temp % 36;
            result = CHARS.charAt(remainder) + result;
            temp = temp / 36;
        }

        if (result.length() == 0) {
            result = "00";
        } else if (result.length() == 1) {
            result = "0" + result;
        }

        return result;
    }
}