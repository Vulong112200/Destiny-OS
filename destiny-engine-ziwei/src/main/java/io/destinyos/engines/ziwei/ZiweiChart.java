package io.destinyos.engines.ziwei;

import io.destinyos.calendar.FiveElement;
import io.destinyos.calendar.LunarDate;
import java.util.List;
import java.util.Map;

/**
 * A finished lá số. Branches are numbered from Tý = 1 to Hợi = 12.
 *
 * @param cells       the twelve cells, index 0 = Tý
 * @param birthStem   1 = Giáp … 10 = Quý, of the lunar birth year
 * @param birthBranch 1 = Tý … 12 = Hợi, of the lunar birth year
 */
public record ZiweiChart(LunarDate lunarBirth, int birthStem, int birthBranch, int hourBranch,
                         boolean male, FiveElement destiny, FiveElement cuc, int cucNumber,
                         List<Cell> cells) {

    /**
     * @param stem        the cell's own can, 1 = Giáp
     * @param majors      chính tinh here, with their brightness letter
     * @param minors      phụ tinh and ring stars, by Vietnamese name
     * @param transforms  LOC, QUYEN, KHOA, KY falling here
     * @param decadeStart first nominal age of the đại hạn running here
     * @param smallYear   branch of the years whose tiểu hạn falls here
     */
    public record Cell(int branch, int stem, Palace palace, boolean body, Map<MajorStar, String> majors,
                       List<String> minors, List<String> transforms, int decadeStart,
                       int smallYear, boolean tuan, boolean triet) {
    }

    public Cell cell(Palace palace) {
        return cells.stream().filter(c -> c.palace() == palace).findFirst().orElseThrow();
    }

    public Cell at(int branch) {
        return cells.get(branch - 1);
    }

    /** The cell facing this one, which an empty palace borrows its stars from. */
    public Cell opposite(Cell cell) {
        return at((cell.branch() + 5) % 12 + 1);
    }

    /** Nominal age (tuổi mụ) in a lunar year. */
    public int ageIn(int lunarYear) {
        return lunarYear - lunarBirth.year() + 1;
    }

    /** Mệnh-style frame of a cell: itself, the one facing it and its two trine partners. */
    public List<Cell> frame(Cell cell) {
        return java.util.stream.Stream.of(0, 6, 4, 8).map(step -> at((cell.branch() - 1 + step) % 12 + 1)).toList();
    }

    /** The cell the tiểu hạn of a lunar year falls on. */
    public Cell smallYearCell(int lunarYear) {
        int branch = Math.floorMod(lunarYear + 8, 12) + 1;
        return cells.stream().filter(c -> c.smallYear() == branch).findFirst().orElseThrow();
    }

    /**
     * The cell a lunar month falls on (斗君): from the year's Thái Tuế count back
     * to the birth month, forward to the birth hour, and that is month one.
     */
    public Cell monthCell(int lunarYear, int month) {
        return at(Math.floorMod(lunarYear + 8 - lunarBirth.month() + hourBranch + month - 1, 12) + 1);
    }

    /** The cell whose đại hạn covers this nominal age; null before the first one starts. */
    public Cell decadeAt(int age) {
        return cells.stream().filter(c -> age >= c.decadeStart() && age < c.decadeStart() + 10)
                .findFirst().orElse(null);
    }
}
