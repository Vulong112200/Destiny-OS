package io.destinyos.engines.iching;

import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.reading.ContentTable;
import io.destinyos.core.reading.Reading;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Polarity;
import io.destinyos.core.signal.Signal;
import java.util.ArrayList;
import java.util.List;

/** The cast told in present-day prose, next to Ngô Tất Tố's translation of the text it rests on. */
final class IChingReadingWriter {

    static final ContentTable CONTENT = ContentTable.load(IChingReadingWriter.class, "/content/iching.txt");

    static final String BASIS = "Lời cổ theo bản dịch Ngô Tất Tố, chiều tốt xấu đọc từ chữ phán trong nguyên văn; "
            + "phần luận do dự án soạn. Khi nhiều hào động, mọi lời hào đều được đưa ra, không chọn thay bạn.";

    private IChingReadingWriter() {
    }

    static String name(Hexagram hexagram) {
        return CONTENT.get("ten." + hexagram.number());
    }

    static String text(Hexagram hexagram) {
        return CONTENT.get("que." + hexagram.number());
    }

    /** @param lines the hào từ evidence of this cast, already chosen by the engine */
    static Evidence write(IChingReading cast, List<Evidence> lines, List<Signal> signals) {
        Hexagram original = cast.originalHexagram();
        Reading reading = new Reading("Quẻ " + name(original), BASIS)
                .section("QUE", "Tình thế: quẻ " + name(original), Dimension.DECISION, text(original), quoted(original))
                .because("Quẻ gốc số " + original.number())
                .deep("QUE", "Quẻ " + name(original) + " khi hỏi về nghề, tiền, tình", Dimension.DECISION,
                        "Quẻ gốc số " + original.number(), areas(original));

        int moving = cast.movingLinePositions().size();
        List<String> texts = new ArrayList<>(List.of(CONTENT.get("dong." + Math.min(moving, 2))
                .replace("{n}", String.valueOf(moving))));
        lines.forEach(e -> texts.add("Hào " + e.fact().get("label") + ": \"" + e.fact().get("nghia") + "\" "
                + verdict((String) e.fact().get("hanTu"))));
        reading.section("QUE", "Chỗ đang chuyển động", Dimension.DECISION, texts)
                .because(moving == 0 ? "Không có hào động" : "Hào động: " + cast.movingLinePositions().stream()
                        .map(String::valueOf).collect(java.util.stream.Collectors.joining(", ")));
        if (moving > 0 && cast.changedHexagram() != null) {
            reading.section("QUE", "Đang đi tới: quẻ " + name(cast.changedHexagram()), Dimension.DECISION,
                    CONTENT.get("bien"), text(cast.changedHexagram()), quoted(cast.changedHexagram()))
                    .because("Quẻ biến số " + cast.changedHexagram().number())
                    .deep("QUE", "Quẻ " + name(cast.changedHexagram()) + " khi hỏi về nghề, tiền, tình",
                            Dimension.DECISION, "Quẻ biến số " + cast.changedHexagram().number(),
                            areas(cast.changedHexagram()));
        }
        // The changed hexagram is where things may go, so it does not steer the advice for now.
        int lean = signals.stream().filter(s -> !s.tag().contains("_QUE_BIEN_"))
                .mapToInt(s -> s.polarity() == Polarity.SUPPORT ? 1 : s.polarity() == Polarity.NEUTRAL ? 0 : -1).sum();
        String advice = CONTENT.get("khuyen." + (lean > 0 ? "THUAN" : lean < 0 ? "CHAM" : "GIUA"));
        return reading.section("QUE", "Nên làm gì", Dimension.DECISION, advice)
                .because("Chữ cát, hung trong lời quẻ gốc và hào động")
                .meaning(Dimension.DECISION, text(original))
                .toEvidence(IChingEngine.ENGINE_ID, IChingEngine.SCHOOL, IChingEngine.RULE_VERSION);
    }

    private static List<String> areas(Hexagram hexagram) {
        String key = "viec." + hexagram.number() + ".";
        return List.of("Nghề. " + CONTENT.get(key + "career"), "Tiền. " + CONTENT.get(key + "finance"),
                "Tình cảm. " + CONTENT.get(key + "relationship"));
    }

    private static String quoted(Hexagram hexagram) {
        return HexagramJudgmentTable.byNumber(hexagram.number())
                .map(j -> "Lời quẻ: \"" + j.nghia() + "\" " + verdict(j.hanTu())).orElse("");
    }

    private static String verdict(String hanTu) {
        List<String> words = CatHungLexicon.scan(hanTu).stream()
                .map(m -> m.hanViet() + (m.polarity() == Polarity.SUPPORT ? " (thuận)"
                        : m.polarity() == Polarity.NEGATIVE ? " (xấu)" : " (cần dè dặt)")).distinct().toList();
        return words.isEmpty() ? "Lời này chỉ tả tình thế, không phán tốt xấu."
                : "Chữ phán: " + String.join(", ", words) + ".";
    }
}
