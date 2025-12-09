import java.math.BigDecimal;

class Util {
    public static String formatBigDecimal(BigDecimal bd) {
        return bd.stripTrailingZeros().toPlainString();
    }
}
