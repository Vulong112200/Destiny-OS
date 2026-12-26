package io.destinyos.engines.ziwei;

import io.destinyos.calendar.HourBranchResolver;
import io.destinyos.calendar.LunarCalendar;
import io.destinyos.calendar.LunarDate;
import io.destinyos.calendar.ZiHourBoundaryPolicy;
import io.destinyos.core.context.CalculationContext;
import io.destinyos.core.context.Gender;
import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.result.EngineResult;
import io.destinyos.core.signal.Dimension;
import io.destinyos.engine.EngineCapability;
import io.destinyos.engine.EngineMetadata;
import io.destinyos.engine.MetaphysicalEngine;
import io.destinyos.engine.MethodologyStatus;
import io.destinyos.engine.SupportedDateRange;
import io.destinyos.engine.ValidationResult;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Tử Vi Đẩu Số by the Thiên Lương school: the chart, its reading and its signals. */
public final class ZiweiEngine implements MetaphysicalEngine<ZiweiInput, ZiweiChart> {

    public static final String ENGINE_ID = "ZIWEI";
    public static final String RULE_VERSION = "1.3";
    public static final String SCHOOL = "Tử Vi Đẩu Số, phái Thiên Lương";

    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    /** The Vietnamese lunar calendar is computed for UTC+7. */
    private static final double CALENDAR_OFFSET = 7.0;

    private static final EngineMetadata METADATA = new EngineMetadata(ENGINE_ID, "Tử Vi Đẩu Số",
            "ZIWEI_THIEN_LUONG", "1.0", RULE_VERSION, SCHOOL,
            "Star placement after doanguyen/lasotuvi (MIT), cross-checked with SylarLong/iztro (MIT); "
                    + "prose written by this project",
            MethodologyStatus.PRODUCTION_READY);

    private static final EngineCapability CAPABILITY = EngineCapability.builder()
            .dimensions(Dimension.CAREER, Dimension.FINANCE, Dimension.RELATIONSHIP, Dimension.HOME,
                    Dimension.TRAVEL, Dimension.HEALTH_REFLECTION, Dimension.TIMING,
                    Dimension.DECISION, Dimension.OTHER)
            .requiresBirthTime(true)
            .requiresLocation(false)
            .requiresName(false)
            .requiresCalendar(true)
            .deterministic(true)
            .requiresSeed(false)
            .supportedDateRange(SupportedDateRange.of(LocalDate.of(1900, 1, 1),
                    LocalDate.of(2100, 12, 31)))
            .build();

    @Override
    public EngineResult<ZiweiChart> calculate(ZiweiInput input, CalculationContext context) {
        var policy = ZiHourBoundaryPolicy.values()[0];
        LocalDate date = HourBranchResolver.rollsOverToNextDay(input.birthTime(), policy)
                ? input.birthDate().plusDays(1) : input.birthDate();
        ZiweiChart chart = ZiweiCalculator.compute(lunar(date),
                HourBranchResolver.branchAt(input.birthTime(), policy).ordinal() + 1,
                input.gender() == Gender.MALE);

        LunarDate today = context == null || context.calculatedAt() == null ? null
                : lunar(LocalDate.ofInstant(context.calculatedAt(), VIETNAM));
        Integer year = today == null ? null : today.year();
        Evidence reading = ZiweiReadingWriter.write(chart, today);
        return EngineResult.success(chart, List.of(chartEvidence(chart, year), reading),
                ZiweiReadingWriter.signals(chart, year, reading.evidenceId()));
    }

    private static LunarDate lunar(LocalDate d) {
        return LunarCalendar.toLunar(d.getDayOfMonth(), d.getMonthValue(), d.getYear(), CALENDAR_OFFSET);
    }

    private static Evidence chartEvidence(ZiweiChart chart, Integer year) {
        LunarDate lunar = chart.lunarBirth();
        Map<String, Object> fact = new LinkedHashMap<>();
        fact.put("lunarDate", lunar.day() + "/" + lunar.month() + (lunar.leap() ? " nhuận" : "")
                + "/" + lunar.year());
        fact.put("yearName", Names.stem(chart.birthStem()) + " " + Names.branch(chart.birthBranch()));
        fact.put("hourName", Names.branch(chart.hourBranch()));
        fact.put("destiny", Names.element(chart.destiny()));
        fact.put("cuc", Names.cuc(chart));
        fact.put("yinYang", (chart.birthBranch() % 2 == 1 ? "Dương " : "Âm ") + (chart.male() ? "Nam" : "Nữ"));
        if (year != null) {
            fact.put("currentYear", year);
            fact.put("currentAge", chart.ageIn(year));
        }
        ZiweiChart.Cell decade = year == null ? null : chart.decadeAt(chart.ageIn(year));
        fact.put("cells", chart.cells().stream().map(c -> {
            Map<String, Object> cell = new LinkedHashMap<>();
            cell.put("branch", Names.branch(c.branch()));
            cell.put("stem", Names.stem(c.stem()));
            cell.put("palace", c.palace().displayName());
            cell.put("body", c.body());
            cell.put("majors", c.majors().entrySet().stream().map(e -> Map.of(
                    "name", e.getKey().displayName(),
                    "brightness", e.getValue() == null ? "" : Names.brightness(e.getValue()))).toList());
            cell.put("minors", c.minors());
            cell.put("transforms", c.transforms().stream().map(Names::transform).toList());
            cell.put("decadeStart", c.decadeStart());
            cell.put("currentDecade", c == decade);
            cell.put("smallYear", Names.branch(c.smallYear()));
            cell.put("currentSmallYear", year != null && c == chart.smallYearCell(year));
            cell.put("tuan", c.tuan());
            cell.put("triet", c.triet());
            cell.put("lean", Integer.signum(ZiweiReadingWriter.balance(chart, c).tone()));
            return cell;
        }).toList());
        return new Evidence(UUID.randomUUID().toString(), ENGINE_ID, SCHOOL, "ZIWEI_CHART",
                RULE_VERSION, Dimension.OTHER, fact, "thien-luong-placement", null, null);
    }

    @Override
    public ValidationResult validateInput(ZiweiInput input) {
        if (input == null || input.birthDate() == null) {
            return ValidationResult.failed("MISSING_BIRTH_DATE", "Tử Vi cần ngày sinh.", ENGINE_ID);
        }
        if (input.birthTime() == null) {
            return ValidationResult.failed("MISSING_BIRTH_TIME",
                    "Tử Vi cần giờ sinh, vì giờ quyết định cung Mệnh.", ENGINE_ID);
        }
        if (input.gender() == null) {
            return ValidationResult.failed("MISSING_GENDER",
                    "Tử Vi cần giới tính, vì nó quyết định chiều Đại Hạn.", ENGINE_ID);
        }
        if (!CAPABILITY.supportedDateRange().covers(input.birthDate())) {
            return ValidationResult.failed("OUTSIDE_SUPPORTED_RANGE",
                    "Lịch âm được tính cho các năm 1900 đến 2100.", ENGINE_ID);
        }
        return ValidationResult.ok();
    }

    @Override
    public EngineCapability capability() {
        return CAPABILITY;
    }

    @Override
    public EngineMetadata metadata() {
        return METADATA;
    }
}
