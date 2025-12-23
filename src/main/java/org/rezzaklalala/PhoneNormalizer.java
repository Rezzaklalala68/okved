package org.rezzaklalala;

public class PhoneNormalizer {

    private PhoneNormalizer() {}

    public record Result(boolean ok, String normalized, String error) {}

    /**
     * Принимаем любые входные данные, извлекаем цифры, строго нормализуем +79XXXXXXXXX.
     */
    public static Result normalizeToPlus79(String input) {
        if (input == null || input.isBlank()) {
            return new Result(false, null, "Пустой ввод");
        }

        String digits = input.replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return new Result(false, null, "Не найдено ни одной цифры");
        }

        String d;
        if (digits.length() == 11 && digits.startsWith("8")) {
            d = "7" + digits.substring(1);
        } else if (digits.length() == 11 && digits.startsWith("7")) {
            d = digits;
        } else if (digits.length() == 10) {
            d = "7" + digits;
        } else {
            return new Result(false, null,
                    "Неверная длина номера после очистки: " + digits.length() + " (нужно 10 или 11 цифр)");
        }

        if (!d.startsWith("79")) {
            return new Result(false, null, "Номер не похож на российский мобильный (+79...), получилось: " + d);
        }

        return new Result(true, "+" + d, null);
    }
}
