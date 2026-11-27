package util;

// metodos estaticos que o sistema inteiro usa
public class Util {

    public static String hora(int h) {
        if (h < 10) {
            return "0" + h + ":00";
        }
        return h + ":00";
    }

    public static boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
