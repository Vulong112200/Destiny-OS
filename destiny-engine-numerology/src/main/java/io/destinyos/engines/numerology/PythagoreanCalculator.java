package io.destinyos.engines.numerology;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

/**
 * Pure computation of the five numbers in {@link NumerologyProfile}
 * (research item R8, Master Spec section 16). Separated from
 * {@link NumerologyEngine} so the arithmetic can be tested without
 * constructing a {@code CalculationContext}.
 */
public final class PythagoreanCalculator {

    private static final String VOWELS = "AEIOU";

    private PythagoreanCalculator() {
    }

    public static NumerologyProfile compute(String fullName, LocalDate birthDate) {
        NormalizedName name = VietnameseNameNormalizer.normalize(fullName);

        return new NumerologyProfile(
                name,
                NumerologyResult.of(NumerologyNumberType.LIFE_PATH, lifePath(birthDate)),
                NumerologyResult.of(NumerologyNumberType.EXPRESSION, sumAllLetters(name.lettersOnly())),
                NumerologyResult.of(NumerologyNumberType.SOUL_URGE, sumVowels(name.displayForm())),
                NumerologyResult.of(NumerologyNumberType.PERSONALITY, sumConsonants(name.displayForm())),
                NumerologyResult.of(NumerologyNumberType.BIRTHDAY,
                        NumerologyReduction.reduce(birthDate.getDayOfMonth()))
        );
    }

    /**
     * Reduces month, day and year <em>separately</em>, then sums and reduces
     * once more (R8's adopted policy) — reducing the whole date as one
     * combined sum can lose a master number that only appears when a
     * component is reduced on its own.
     */
    static int lifePath(LocalDate birthDate) {
        int month = NumerologyReduction.reduce(birthDate.getMonthValue());
        int day = NumerologyReduction.reduce(birthDate.getDayOfMonth());
        int year = NumerologyReduction.reduce(sumOfDigits(birthDate.getYear()));

        return NumerologyReduction.reduce(month + day + year);
    }

    static int sumAllLetters(String lettersOnly) {
        int sum = 0;
        for (char c : lettersOnly.toCharArray()) {
            sum += PythagoreanLetterTable.valueOf(c);
        }
        return NumerologyReduction.reduce(sum);
    }

    /** @param name with its word breaks, since a Y only looks at its neighbours inside the word */
    static int sumVowels(String name) {
        return NumerologyReduction.reduce(sumWhere(name, true));
    }

    static int sumConsonants(String name) {
        return NumerologyReduction.reduce(sumWhere(name, false));
    }

    private static int sumWhere(String name, boolean vowels) {
        String upper = name.toUpperCase(Locale.ROOT);
        int sum = 0;
        for (int i = 0; i < upper.length(); i++) {
            char c = upper.charAt(i);
            if (Character.isLetter(c) && isVowel(upper, i) == vowels) {
                sum += PythagoreanLetterTable.valueOf(c);
            }
        }
        return sum;
    }

    /** Y is a vowel unless another vowel touches it: Lý, Vỹ yes; Nguyễn, Thúy, Yến no. */
    private static boolean isVowel(String upper, int i) {
        if (upper.charAt(i) != 'Y') {
            return VOWELS.indexOf(upper.charAt(i)) >= 0;
        }
        return !(i > 0 && VOWELS.indexOf(upper.charAt(i - 1)) >= 0)
                && !(i + 1 < upper.length() && VOWELS.indexOf(upper.charAt(i + 1)) >= 0);
    }

    /** Always 1 to 9: the nine-year cycle has no place for master numbers. */
    static int personalYear(LocalDate birthDate, int year) {
        return singleDigit(birthDate.getMonthValue() + birthDate.getDayOfMonth() + sumOfDigits(year));
    }

    record Pinnacle(int order, int value, String ages) {
    }

    /**
     * The four pinnacles: month+day, day+year, the sum of those two, month+year.
     * The first ends at 36 minus the single-digit Life Path; the next two last nine years each.
     */
    static Pinnacle pinnacleAt(LocalDate birthDate, int age) {
        int month = NumerologyReduction.reduce(birthDate.getMonthValue());
        int day = NumerologyReduction.reduce(birthDate.getDayOfMonth());
        int year = NumerologyReduction.reduce(sumOfDigits(birthDate.getYear()));
        int first = NumerologyReduction.reduce(month + day);
        int second = NumerologyReduction.reduce(day + year);
        int end = 36 - singleDigit(lifePath(birthDate));
        if (age <= end) {
            return new Pinnacle(1, first, "đến " + end + " tuổi");
        }
        if (age <= end + 9) {
            return new Pinnacle(2, second, (end + 1) + " đến " + (end + 9) + " tuổi");
        }
        if (age <= end + 18) {
            return new Pinnacle(3, NumerologyReduction.reduce(first + second),
                    (end + 10) + " đến " + (end + 18) + " tuổi");
        }
        return new Pinnacle(4, NumerologyReduction.reduce(month + year), "từ " + (end + 19) + " tuổi");
    }

    /** All four, in order. */
    static List<Pinnacle> pinnacles(LocalDate birthDate) {
        int end = 36 - singleDigit(lifePath(birthDate));
        return IntStream.of(0, end + 1, end + 10, end + 19).mapToObj(age -> pinnacleAt(birthDate, age)).toList();
    }

    /** The personal year plus the calendar month, again 1 to 9. */
    static int personalMonth(LocalDate birthDate, int year, int month) {
        return singleDigit(personalYear(birthDate, year) + month);
    }

    /** Digits 1 to 9 that no letter of the name carries. */
    static List<Integer> missingDigits(String lettersOnly) {
        return IntStream.rangeClosed(1, 9)
                .filter(n -> lettersOnly.chars().noneMatch(c -> PythagoreanLetterTable.valueOf((char) c) == n))
                .boxed().toList();
    }

    static int singleDigit(int n) {
        while (n > 9) {
            n = sumOfDigits(n);
        }
        return n;
    }

    private static int sumOfDigits(int n) {
        int sum = 0;
        n = Math.abs(n);
        while (n > 0) {
            sum += n % 10;
            n /= 10;
        }
        return sum;
    }
}
