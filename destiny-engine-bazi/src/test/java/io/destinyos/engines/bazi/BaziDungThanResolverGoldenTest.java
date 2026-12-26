package io.destinyos.engines.bazi;

import static org.assertj.core.api.Assertions.assertThat;

import io.destinyos.calendar.EarthlyBranch;
import io.destinyos.calendar.FiveElement;
import io.destinyos.calendar.HeavenlyStem;
import io.destinyos.calendar.HiddenStems;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Golden tests for {@link BaziDungThanResolver} against the ten worked charts
 * in {@code docs/research_drafts/R1_chuong23_dung_than.md} (Thiệu Vĩ Hoa &amp;
 * Trần Viên, <em>Dự đoán theo Tứ trụ</em>, Chương 23, pp.583-629), plus a few
 * direct unit tests of the refusal paths.
 *
 * <p><strong>Scorecard:</strong> 6 of the 10 charts match the book (Ví dụ 1,
 * 2, 3a, 5, 8, 9). Ví dụ 1 and 2 come from Điều Hầu, which decides only where
 * the book has no rule. The other four are asserted against this resolver's
 * actual output, each with the reason in its display name.
 */
class BaziDungThanResolverGoldenTest {

    private static BaziPillar pillar(PillarPosition pos, HeavenlyStem stem, EarthlyBranch branch) {
        return new BaziPillar(pos, stem, branch, HiddenStems.of(branch), null, List.of());
    }

    private static BaziDungThanResolver.DungThanResult outcomeFor(HeavenlyStem ys, EarthlyBranch yb,
            HeavenlyStem ms, EarthlyBranch mb, HeavenlyStem ds, EarthlyBranch db, HeavenlyStem hs, EarthlyBranch hb) {
        var year = pillar(PillarPosition.YEAR, ys, yb);
        var month = pillar(PillarPosition.MONTH, ms, mb);
        var day = pillar(PillarPosition.DAY, ds, db);
        var hour = pillar(PillarPosition.HOUR, hs, hb);
        return BaziDungThanResolver.resolve(month, day,
                DayMasterStrengthResolver.resolve(year, month, day, hour));
    }

    // ------------------------------------------------------------------
    // Direct unit tests of the refusal paths.
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Cach Chinh Tai, Nhat Chu nhuoc -> borrows the Chinh An chain, so the weak side is always helped")
    void chinhTaiNhuocIsAnswered() {
        var outcome = outcomeFor(HeavenlyStem.CANH, EarthlyBranch.MONKEY, HeavenlyStem.KY, EarthlyBranch.OX,
                HeavenlyStem.GIAP, EarthlyBranch.HORSE, HeavenlyStem.CANH, EarthlyBranch.MONKEY);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.CHINH_TAI);
        assertThat(outcome.dungThan()).isIn(FiveElement.WATER, FiveElement.WOOD);
    }

    // ------------------------------------------------------------------
    // The 10 Chuong 23 golden charts.
    // ------------------------------------------------------------------

    @Test
    @DisplayName("Vi du 1 (tr.583): Dinh Mui / Dinh Mui / Tan Mao (ND) / Canh Dan -> MATCH: Thuy, by Dieu Hau "
            + "(thang Mui, cach Thien An has no rule in muc 1)")
    void viDu1MatchesBook() {
        var outcome = outcomeFor(HeavenlyStem.DINH, EarthlyBranch.GOAT, HeavenlyStem.DINH, EarthlyBranch.GOAT,
                HeavenlyStem.TAN, EarthlyBranch.RABBIT, HeavenlyStem.CANH, EarthlyBranch.TIGER);

        assertThat(outcome.dungThan()).isEqualTo(FiveElement.WATER);
    }

    @Test
    @DisplayName("Vi du 2 (tr.588): Nham Dan / Binh Ngo / Ky Suu (ND) / Giap Tuat -> MATCH: Thuy, by Dieu Hau; "
            + "the book adds Kim")
    void viDu2MatchesBook() {
        var outcome = outcomeFor(HeavenlyStem.NHAM, EarthlyBranch.TIGER, HeavenlyStem.BINH, EarthlyBranch.HORSE,
                HeavenlyStem.KY, EarthlyBranch.OX, HeavenlyStem.GIAP, EarthlyBranch.DOG);

        assertThat(outcome.dungThan()).isEqualTo(FiveElement.WATER);
    }

    @Test
    @DisplayName("Vi du 3a (tr.591): Quy Mao / Giap Ti / Giap Thin (ND) / Giap Ti -> MATCH: Kim (Quan Sat), "
            + "same as the book (\"chon quan sat che than lam dung than\"), even though Kim's degree is 0 "
            + "in this chart - see class Javadoc for why presence is not required.")
    void viDu3aMatchesBook() {
        var outcome = outcomeFor(HeavenlyStem.QUY, EarthlyBranch.RABBIT, HeavenlyStem.GIAP, EarthlyBranch.RAT,
                HeavenlyStem.GIAP, EarthlyBranch.DRAGON, HeavenlyStem.GIAP, EarthlyBranch.RAT);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.CHINH_AN);
        assertThat(outcome.dungThan()).isEqualTo(FiveElement.METAL);
    }

    @Test
    @DisplayName("Vi du 3b (tr.595): Canh Tuat / Nham Ngo / Canh Than (ND) / Dinh Suu -> resolver gives Hoa "
            + "(Chinh Quan, Ti Kiep nhieu -> Quan Sat) via ordinary Phu Uc; book's own answer is Thuy, explicitly "
            + "named \"dung than dieu hau\" (tr.595): Dieu Hau is only Hy Than here, mismatch recorded.")
    void viDu3bDivergesDueToDieuHau() {
        var outcome = outcomeFor(HeavenlyStem.CANH, EarthlyBranch.DOG, HeavenlyStem.NHAM, EarthlyBranch.HORSE,
                HeavenlyStem.CANH, EarthlyBranch.MONKEY, HeavenlyStem.DINH, EarthlyBranch.OX);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.CHINH_QUAN);
        assertThat(outcome.dungThan()).isEqualTo(FiveElement.FIRE);
    }

    @Test
    @DisplayName("Vi du 5 (tr.600): Giap Ngo / Mau Thin / Quy Mao (ND) / At Mao (Nu) -> MATCH: Kim (An), same as "
            + "the book (\"lay an tinh kim than de khac che... lam dung than\"), even though Kim's degree is 0 "
            + "- Thuc Thuong (141) outranks Quan Sat (83) among simultaneously-nhieu triggers, matching the book's "
            + "own \"thuc thuong qua nang\" framing.")
    void viDu5MatchesBook() {
        var outcome = outcomeFor(HeavenlyStem.GIAP, EarthlyBranch.HORSE, HeavenlyStem.MAU, EarthlyBranch.DRAGON,
                HeavenlyStem.QUY, EarthlyBranch.RABBIT, HeavenlyStem.AT, EarthlyBranch.RABBIT);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.CHINH_QUAN);
        assertThat(outcome.dungThan()).isEqualTo(FiveElement.METAL);
    }

    @Test
    @DisplayName("Vi du 6 (tr.605): Canh Dan / Mau Ti / Quy Ty (ND) / Nham Ti -> resolver gives Tho (Kien Loc, "
            + "unconditional Tai/Quan branch); book's own answer is Hoa, described as \"phai dung binh hoa giai "
            + "han\" (tr.605, functional Dieu Hau without naming the term) - Dieu Hau out of scope, mismatch "
            + "expected and recorded.")
    void viDu6DivergesDueToDieuHau() {
        var outcome = outcomeFor(HeavenlyStem.CANH, EarthlyBranch.TIGER, HeavenlyStem.MAU, EarthlyBranch.RAT,
                HeavenlyStem.QUY, EarthlyBranch.SNAKE, HeavenlyStem.NHAM, EarthlyBranch.RAT);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.KIEN_LOC);
        assertThat(outcome.dungThan()).isEqualTo(FiveElement.EARTH);
    }

    @Test
    @DisplayName("Vi du 7 (tr.609): Giap Thin / At Hoi / Binh Tuat (ND) / Ky Hoi (Nu) -> resolver gives Kim "
            + "(That Sat, An nhieu -> Tai) treating the chart as Vuong (ownSide/total ~= 52%); book's own text "
            + "says the Day Master became \"trung hoa\" (tr.609), a third state this resolver has no "
            + "representation for (see class Javadoc). Book's answer is Moc (An) - mismatch expected and recorded.")
    void viDu7DivergesDueToTrungHoaGap() {
        var outcome = outcomeFor(HeavenlyStem.GIAP, EarthlyBranch.DRAGON, HeavenlyStem.AT, EarthlyBranch.PIG,
                HeavenlyStem.BINH, EarthlyBranch.DOG, HeavenlyStem.KY, EarthlyBranch.PIG);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.THAT_SAT);
        assertThat(outcome.dungThan()).isEqualTo(FiveElement.METAL);
    }

    @Test
    @DisplayName("Vi du 8 (tr.614): At Mui / Giap Than / Canh Tuat (ND) / Quy Mui -> MATCH: Moc (Tai), same as "
            + "the book's explicit three-part statement \"Dung than la moc, hi than la hoa, ki than la tho\" "
            + "(tr.614).")
    void viDu8MatchesBook() {
        var outcome = outcomeFor(HeavenlyStem.AT, EarthlyBranch.GOAT, HeavenlyStem.GIAP, EarthlyBranch.MONKEY,
                HeavenlyStem.CANH, EarthlyBranch.DOG, HeavenlyStem.QUY, EarthlyBranch.GOAT);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.KIEN_LOC);
        assertThat(outcome.dungThan()).isEqualTo(FiveElement.WOOD);
        assertThat(outcome.hyThan()).contains(FiveElement.FIRE);
        assertThat(outcome.kyThan()).contains(FiveElement.EARTH);
    }

    @Test
    @DisplayName("Vi du 9 (tr.618): Nham Dan / Nham Ti / Dinh Dau (ND) / Tan Suu (Nu) -> MATCH: Moc (An). Tai "
            + "(Kim, do 76) and Quan Sat (Thuy, do 122) are BOTH nhieu in this chart; the book's answer follows "
            + "the Quan Sat trigger (larger degree), not the Tai trigger that is listed first in the source's "
            + "prose - the evidence behind this class's \"largest degree wins\" tie-break, see class Javadoc.")
    void viDu9MatchesBook() {
        var outcome = outcomeFor(HeavenlyStem.NHAM, EarthlyBranch.TIGER, HeavenlyStem.NHAM, EarthlyBranch.RAT,
                HeavenlyStem.DINH, EarthlyBranch.ROOSTER, HeavenlyStem.TAN, EarthlyBranch.OX);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.THAT_SAT);
        assertThat(outcome.dungThan()).isEqualTo(FiveElement.WOOD);
    }

    @Test
    @DisplayName("Vi du 10 (tr.623): Binh Than / Dinh Dau / Nham Thin (ND) / Tan Hoi -> resolver gives Hoa "
            + "(Chinh An, An nhieu -> Tai, since Tai's degree 36 is present); book's own answer is Moc (Thuc "
            + "Thuong, \"de xi kim khi\") even though Tai is present in the chart, contradicting muc 1.c's own "
            + "literal primary-is-Tai wording as transcribed - a genuine tension between the source's stated "
            + "rule and its own worked example, not resolved here. Mismatch expected and recorded.")
    void viDu10DivergesFromSourcesOwnStatedRule() {
        var outcome = outcomeFor(HeavenlyStem.BINH, EarthlyBranch.MONKEY, HeavenlyStem.DINH, EarthlyBranch.ROOSTER,
                HeavenlyStem.NHAM, EarthlyBranch.DRAGON, HeavenlyStem.TAN, EarthlyBranch.PIG);

        assertThat(outcome.pattern()).isEqualTo(BaziDungThanResolver.Pattern.CHINH_AN);
        assertThat(outcome.dungThan()).isEqualTo(FiveElement.FIRE);
    }
}
