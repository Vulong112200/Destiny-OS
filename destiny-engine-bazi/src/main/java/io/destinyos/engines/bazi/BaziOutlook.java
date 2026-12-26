package io.destinyos.engines.bazi;

import static io.destinyos.calendar.EarthlyBranch.*;

import io.destinyos.calendar.CanChiPillar;
import io.destinyos.calendar.EarthlyBranch;
import io.destinyos.calendar.FiveElement;
import io.destinyos.calendar.HeavenlyStem;
import io.destinyos.calendar.HiddenStems;
import io.destinyos.calendar.JulianDay;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * What the chart says about its owner now: the leading Thập Thần, Thần Sát,
 * the running Đại Vận and the current Lưu Niên with its clashes.
 *
 * <p>A period's {@code lean} is 1 when its elements favour Dụng/Hỷ Thần, -1
 * when they favour Kỵ Thần and 0 when they cancel out, the branch counting
 * double the stem. {@code luck}/{@code year} are null when no luck
 * cycle has started or no calculation date was supplied.
 *
 * @param decades every Đại Vận of the chart in order; empty without a gender
 * @param months  the twelve solar-term months of {@code year}, Dần first
 * @param years   the ten calendar years starting with {@code year}
 * @param stars Thần Sát found in the chart; Kình Dương follows the common
 *              table (Ất at Thìn), Đào Hoa/Dịch Mã/Hoa Cái are read from both
 *              the year and the day branch
 */
public record BaziOutlook(TenGod leadingGod, TenGod spouseGod, List<ShenSha> stars,
                          Period luck, Period year, List<Period> decades, List<Period> months,
                          List<Period> years) {

    public enum ShenSha { THIEN_AT, DAO_HOA, DICH_MA, VAN_XUONG, HOA_CAI, KINH_DUONG }

    /** One luck decade or one calendar year. {@code branchGod} is the branch's principal hidden stem. {@code clashes}/{@code combines} are natal pillars. */
    public record Period(HeavenlyStem stem, EarthlyBranch branch, int fromYear, int toYear,
                         TenGod god, int lean, TenGod branchGod, int branchLean, List<PillarPosition> clashes,
                         List<PillarPosition> combines) {
    }

    static BaziOutlook of(List<BaziPillar> pillars, LuckCycles cycles,
                          BaziDungThanResolver.DungThanResult dungThan, LocalDate today) {
        BaziPillar day = pillars.get(2);
        Period luck = null;
        Period year = null;
        List<Period> decades = cycles == null ? List.of() : cycles.pillars().stream().map(p -> {
            int from = p.startDate().getYear();
            return period(p.stem(), p.branch(), from, from + LuckCycles.YEARS_PER_PERIOD - 1, pillars, dungThan);
        }).toList();
        List<Period> months = new ArrayList<>();
        List<Period> years = new ArrayList<>();
        if (today != null) {
            if (cycles != null) {
                long started = cycles.pillars().stream().filter(p -> !p.startDate().isAfter(today)).count();
                luck = started == 0 ? null : decades.get((int) started - 1);
            }
            LocalDateTime noon = today.atTime(12, 0);
            int baziYear = BaziPillarResolver.baziYear(today,
                    BaziPillarResolver.solarMonthIndex(JulianDay.fromLocalDateTime(noon, 7.0)));
            for (int y = baziYear; y < baziYear + 10; y++) {
                CanChiPillar pillar = BaziPillarResolver.yearPillar(y);
                years.add(period(pillar.stem(), pillar.branch(), y, y, pillars, dungThan));
            }
            year = years.get(0);
            for (int i = 1; i <= 12; i++) {
                CanChiPillar month = BaziPillarResolver.monthPillar(baziYear, i);
                months.add(period(month.stem(), month.branch(), baziYear, baziYear, pillars, dungThan));
            }
        }
        return new BaziOutlook(leadingGod(pillars),
                TenGods.of(day.stem(), HiddenStems.of(day.branch()).principal()),
                stars(pillars), luck, year, decades, List.copyOf(months), List.copyOf(years));
    }

    private static Period period(HeavenlyStem stem, EarthlyBranch branch, int from, int to,
                                 List<BaziPillar> pillars,
                                 BaziDungThanResolver.DungThanResult dungThan) {
        List<PillarPosition> clashes = new ArrayList<>();
        List<PillarPosition> combines = new ArrayList<>();
        for (BaziPillar p : pillars) {
            if (BranchRelations.isLucXung(branch, p.branch())) {
                clashes.add(p.position());
            }
            if (BranchRelations.LUC_HOP.stream().anyMatch(h -> h.matches(branch, p.branch()))) {
                combines.add(p.position());
            }
        }
        int lean = Integer.signum(
                2 * leaning(branch.element(), dungThan) + leaning(stem.element(), dungThan));
        return new Period(stem, branch, from, to, TenGods.of(pillars.get(2).stem(), stem), lean,
                TenGods.of(pillars.get(2).stem(), HiddenStems.of(branch).principal()),
                Integer.signum(leaning(branch.element(), dungThan)),
                List.copyOf(clashes), List.copyOf(combines));
    }

    /** 2 for the Dụng Thần, 1 for a Hỷ Thần, -1 for a Kỵ Thần, 0 otherwise. */
    static int leaning(FiveElement element, BaziDungThanResolver.DungThanResult dungThan) {
        if (element == dungThan.dungThan()) {
            return 2;
        }
        return dungThan.hyThan().contains(element) ? 1 : dungThan.kyThan().contains(element) ? -1 : 0;
    }

    /** Month command counts 3, each visible stem 2, each other branch's principal stem 1. */
    private static TenGod leadingGod(List<BaziPillar> pillars) {
        HeavenlyStem dayMaster = pillars.get(2).stem();
        Map<TenGod, Integer> weight = new EnumMap<>(TenGod.class);
        TenGod month = TenGods.of(dayMaster, HiddenStems.of(pillars.get(1).branch()).principal());
        for (BaziPillar p : pillars) {
            weight.merge(TenGods.of(dayMaster, HiddenStems.of(p.branch()).principal()),
                    p.position() == PillarPosition.MONTH ? 3 : 1, Integer::sum);
            if (p.position() != PillarPosition.DAY) {
                weight.merge(TenGods.of(dayMaster, p.stem()), 2, Integer::sum);
            }
        }
        TenGod best = month;
        for (var e : weight.entrySet()) {
            if (e.getValue() > weight.get(best)) {
                best = e.getKey();
            }
        }
        return best;
    }

    private static List<ShenSha> stars(List<BaziPillar> pillars) {
        HeavenlyStem dm = pillars.get(2).stem();
        List<EarthlyBranch> branches = pillars.stream().map(BaziPillar::branch).toList();
        EarthlyBranch yearBranch = pillars.get(0).branch();
        EarthlyBranch dayBranch = pillars.get(2).branch();
        List<ShenSha> found = new ArrayList<>();
        if (nobleOf(dm).stream().anyMatch(branches::contains)) {
            found.add(ShenSha.THIEN_AT);
        }
        if (branches.contains(blossomOf(yearBranch)) || branches.contains(blossomOf(dayBranch))) {
            found.add(ShenSha.DAO_HOA);
        }
        if (branches.contains(horseOf(yearBranch)) || branches.contains(horseOf(dayBranch))) {
            found.add(ShenSha.DICH_MA);
        }
        if (branches.contains(scholarOf(dm))) {
            found.add(ShenSha.VAN_XUONG);
        }
        // Hoa Cái is itself the third member of the trio, so the branch it is
        // read from must be a different pillar's.
        if (canopyFrom(yearBranch, branches, 0) || canopyFrom(dayBranch, branches, 2)) {
            found.add(ShenSha.HOA_CAI);
        }
        if (branches.contains(bladeOf(dm))) {
            found.add(ShenSha.KINH_DUONG);
        }
        return List.copyOf(found);
    }

    private static boolean canopyFrom(EarthlyBranch from, List<EarthlyBranch> branches, int skip) {
        EarthlyBranch canopy = canopyOf(from);
        for (int i = 0; i < branches.size(); i++) {
            if (i != skip && branches.get(i) == canopy) {
                return true;
            }
        }
        return false;
    }

    private static List<EarthlyBranch> nobleOf(HeavenlyStem dm) {
        return switch (dm) {
            case GIAP, MAU, CANH -> List.of(OX, GOAT);
            case AT, KY -> List.of(RAT, MONKEY);
            case BINH, DINH -> List.of(PIG, ROOSTER);
            case NHAM, QUY -> List.of(RABBIT, SNAKE);
            case TAN -> List.of(TIGER, HORSE);
        };
    }

    private static EarthlyBranch blossomOf(EarthlyBranch b) {
        return switch (b) {
            case MONKEY, RAT, DRAGON -> ROOSTER;
            case TIGER, HORSE, DOG -> RABBIT;
            case SNAKE, ROOSTER, OX -> HORSE;
            case PIG, RABBIT, GOAT -> RAT;
        };
    }

    private static EarthlyBranch horseOf(EarthlyBranch b) {
        return switch (b) {
            case MONKEY, RAT, DRAGON -> TIGER;
            case TIGER, HORSE, DOG -> MONKEY;
            case SNAKE, ROOSTER, OX -> PIG;
            case PIG, RABBIT, GOAT -> SNAKE;
        };
    }

    private static EarthlyBranch canopyOf(EarthlyBranch b) {
        return switch (b) {
            case MONKEY, RAT, DRAGON -> DRAGON;
            case TIGER, HORSE, DOG -> DOG;
            case SNAKE, ROOSTER, OX -> OX;
            case PIG, RABBIT, GOAT -> GOAT;
        };
    }

    private static EarthlyBranch scholarOf(HeavenlyStem dm) {
        return switch (dm) {
            case GIAP -> SNAKE;
            case AT -> HORSE;
            case BINH, MAU -> MONKEY;
            case DINH, KY -> ROOSTER;
            case CANH -> PIG;
            case TAN -> RAT;
            case NHAM -> TIGER;
            case QUY -> RABBIT;
        };
    }

    private static EarthlyBranch bladeOf(HeavenlyStem dm) {
        return switch (dm) {
            case GIAP -> RABBIT;
            case AT -> DRAGON;
            case BINH, MAU -> HORSE;
            case DINH, KY -> GOAT;
            case CANH -> ROOSTER;
            case TAN -> DOG;
            case NHAM -> RAT;
            case QUY -> OX;
        };
    }
}
