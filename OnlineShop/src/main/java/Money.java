import java.math.BigDecimal;
import java.math.RoundingMode;

// Денежные суммы храним точно, без ошибок округления double.
public final class Money {
    private Money() { }

    public static BigDecimal parse(String text) {
        try {
            return valid(new BigDecimal(text.trim().replace(',', '.')));
        } catch (NumberFormatException e) {
            throw new CustomException("Введите корректную денежную сумму.");
        }
    }

    public static BigDecimal valid(BigDecimal value) {
        if (value == null || value.signum() < 0 || value.compareTo(new BigDecimal("99999999.99")) > 0) {
            throw new CustomException("Сумма должна быть от 0 до 99 999 999,99.");
        }
        try {
            return value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new CustomException("В сумме допускается не более двух знаков после запятой.");
        }
    }
}
