package io.destinyos.engines.bazi;

import io.destinyos.calendar.EarthlyBranch;
import io.destinyos.calendar.HeavenlyStem;
import io.destinyos.calendar.SolarTerm;
import io.destinyos.core.context.Uncertainty;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A constructed Tứ Trụ chart. Only the hour pillar may be missing, when the
 * birth hour is unknown; everything else is then read from three pillars.
 *
 * @param yearPillar        Trụ Năm, under {@code yearBoundary}
 * @param monthPillar       Trụ Tháng, from the solar term at birth
 * @param dayPillar         Trụ Ngày; its stem is the Nhật Chủ
 * @param hourPillar        Trụ Giờ, or {@code null} without an exact hour
 * @param yearBoundary      which convention decided the year pillar (R18)
 * @param baziYear          the Lập Xuân-based year number the year pillar was
 *                          derived from — often one less than the Gregorian
 *                          year for January and early-February births, which
 *                          is exactly the fact users find surprising
 * @param solarTermAtBirth  the Tiết Khí containing the birth instant
 * @param solarMonthIndex   1-12 with Dần = 1, the solar-term month the month
 *                          pillar was derived from (not a lunar month number)
 * @param localSolarDateTime the local time actually used, after the R10 solar
 *                          correction when longitude was known
 * @param elementTally      integer element counts, in three ungrouped tallies
 * @param luckCycles        the Đại Vận sequence (R2), or {@code null} when no
 *                          gender was supplied — the direction depends on it
 *                          and there is no defensible default
 * @param dayMasterStrength Thiệu Vĩ Hoa's point score, see {@link DayMasterStrengthResolver}
 * @param dungThan          Dụng/Hỷ/Kỵ Thần, see {@link BaziDungThanResolver}
 * @param outlook           leading Thập Thần, Thần Sát, current Đại Vận and Lưu Niên
 * @param uncertainties     conditions that must reach the user (ADR D3)
 */
public record BaziChart(
        BaziPillar yearPillar,
        BaziPillar monthPillar,
        BaziPillar dayPillar,
        BaziPillar hourPillar,
        BaziYearBoundary yearBoundary,
        int baziYear,
        SolarTerm solarTermAtBirth,
        int solarMonthIndex,
        LocalDateTime localSolarDateTime,
        ElementTally elementTally,
        LuckCycles luckCycles,
        DayMasterStrength dayMasterStrength,
        BaziDungThanResolver.DungThanResult dungThan,
        BaziOutlook outlook,
        List<Uncertainty> uncertainties
) {
    public BaziChart {
        Objects.requireNonNull(yearPillar, "yearPillar");
        Objects.requireNonNull(monthPillar, "monthPillar");
        Objects.requireNonNull(dayPillar, "dayPillar");
        Objects.requireNonNull(yearBoundary, "yearBoundary");
        Objects.requireNonNull(solarTermAtBirth, "solarTermAtBirth");
        Objects.requireNonNull(elementTally, "elementTally");
        Objects.requireNonNull(dayMasterStrength, "dayMasterStrength");
        Objects.requireNonNull(dungThan, "dungThan");
        Objects.requireNonNull(outlook, "outlook");
        uncertainties = uncertainties == null ? List.of() : List.copyOf(uncertainties);
    }

    /** The Nhật Chủ — the day pillar's stem. */
    public HeavenlyStem dayMaster() {
        return dayPillar.stem();
    }

    /** All present pillars, in Year-Month-Day-Hour order. */
    public List<BaziPillar> pillars() {
        return hourPillar == null
                ? List.of(yearPillar, monthPillar, dayPillar)
                : List.of(yearPillar, monthPillar, dayPillar, hourPillar);
    }

    public boolean hasHourPrecision() {
        return hourPillar != null;
    }

    /** The month pillar's branch, i.e. which solar-term month this is. */
    public EarthlyBranch solarMonthBranch() {
        return monthPillar.branch();
    }

    /** The Đại Vận sequence, absent when no gender was supplied (R2). */
    public Optional<LuckCycles> luckCyclesIfPresent() {
        return Optional.ofNullable(luckCycles);
    }
}
