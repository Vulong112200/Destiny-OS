package io.destinyos.ai;

import io.destinyos.core.signal.Applicability;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Polarity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The synthesis written without an LLM (ADR D8). With AI off, which is the
 * default, this is the reading people get: an answer first, then each life
 * area with where the systems agree and differ, then what to do.
 *
 * <p>Every claim comes from {@link NarrativeInput}; this class only counts
 * which way the signals lean and quotes the engines' own authored text.
 */
final class HardDataNarrativeFallback {

    private static final int MAX_AREAS = 4;
    private static final int MAX_KEY_SIGNALS = 8;

    /** The order areas are discussed in; OTHER only speaks when nothing else does. */
    private static final List<Dimension> ORDER = List.of(Dimension.CAREER, Dimension.FINANCE,
            Dimension.RELATIONSHIP, Dimension.DECISION, Dimension.TIMING, Dimension.HOME,
            Dimension.TRAVEL, Dimension.HEALTH_REFLECTION, Dimension.DAILY, Dimension.OTHER);

    /** Systems that read this moment; the rest read a birth chart or a name, so a longer stretch of life. */
    private static final Set<String> OF_THE_MOMENT = Set.of("tarot", "kinh dịch");

    /** Birth-chart systems fill these with the current year, not with the topic that was asked about. */
    private static final Set<Dimension> PRESENT = Set.of(Dimension.DECISION, Dimension.TIMING, Dimension.DAILY);

    private HardDataNarrativeFallback() {
    }

    static NarrativeResponse build(NarrativeInput input, FallbackReason reason) {
        List<NarrativeSignalItem> signals = relevant(input);
        Map<Dimension, List<NarrativeSignalItem>> areas = new LinkedHashMap<>();
        for (Dimension d : ORDER) {
            List<NarrativeSignalItem> here = signals.stream().filter(s -> s.dimension() == d).toList();
            if (!here.isEmpty() && areas.size() < MAX_AREAS && (d != Dimension.OTHER || areas.isEmpty())) {
                areas.put(d, here);
            }
        }
        List<String> engines = signals.stream().map(NarrativeSignalItem::engine).distinct().toList();

        List<String> paragraphs = new ArrayList<>();
        paragraphs.add(opening(input, reason, areas, engines));
        Set<String> said = new HashSet<>();
        areas.forEach((d, here) -> paragraphs.add(area(here, said)));
        if (!areas.isEmpty()) {
            paragraphs.add(closing(areas));
        }

        List<String> keySignals = signals.stream()
                .filter(s -> areas.containsKey(s.dimension()) || s.critical())
                .sorted(Comparator.comparingInt(HardDataNarrativeFallback::weight).reversed())
                .limit(MAX_KEY_SIGNALS).map(HardDataNarrativeFallback::renderSignal).toList();

        // One system disagreeing with itself is already told in its area above.
        List<NarrativeConflictItem> between = input.conflicts().stream()
                .filter(c -> c.involvedEngines().size() >= 2).toList();
        List<String> conflicts = between.stream()
                .map(c -> c.typeLabelVi() + (c.dimension() != null ? " ở " + c.dimension() : "")
                        + ": " + c.description())
                .toList();

        List<String> cautions = new ArrayList<>(input.warnings());
        cautions.addAll(input.limitations());

        List<String> questions = new ArrayList<>(between.stream()
                .map(c -> "Giữa " + String.join(" và ", c.involvedEngines())
                        + ", môn nào đang nói đúng chuyện của bạn hơn?")
                .distinct().toList());
        questions.add("Đoạn nào ở trên khiến bạn gật đầu ngay, và đoạn nào bạn muốn cãi lại? "
                + "Chỗ muốn cãi thường đáng nghĩ thêm.");

        return new NarrativeResponse(String.join("\n\n", paragraphs), keySignals, conflicts, cautions, questions);
    }

    /** Falls back to everything when the scenario's own areas got no signal at all. */
    private static List<NarrativeSignalItem> relevant(NarrativeInput input) {
        List<NarrativeSignalItem> inScope = input.signals().stream()
                .filter(s -> s.critical() || input.scenarioRelevantDimensions().contains(s.dimension())).toList();
        return inScope.isEmpty() ? input.signals() : inScope;
    }

    private static String opening(NarrativeInput input, FallbackReason reason,
                                  Map<Dimension, List<NarrativeSignalItem>> areas, List<String> engines) {
        StringBuilder text = new StringBuilder();
        if (reason != FallbackReason.AI_DISABLED) {
            text.append("Không thể tạo phần diễn giải AI lúc này. Dữ liệu tính toán gốc vẫn được giữ nguyên, "
                    + "và đây là bản tổng luận soạn sẵn. ");
        }
        if (input.question() != null) {
            text.append("Bạn hỏi: \"").append(input.question()).append("\". ");
        }
        if (input.focusLabel() != null) {
            text.append("Điều bạn quan tâm: ").append(input.focusLabel()).append(". ");
        }
        if (areas.isEmpty()) {
            return text.append("Lần xem này chưa có tín hiệu nào đủ rõ để nghiêng hẳn về bên nào. "
                    + "Hãy đọc phần luận của từng môn bên dưới.").toString();
        }
        String who = engines.size() == 1 ? engines.get(0) : String.join(", ", engines.subList(0, engines.size() - 1))
                + " và " + engines.get(engines.size() - 1);
        int lean = lean(topical(areas).values().stream().flatMap(List::stream).toList());
        text.append(switch (lean) {
            case 1 -> "Nhìn chung, " + who + " nghiêng về phía thuận. Cửa đang hé, phần còn lại là bạn có bước qua "
                    + "hay không, và bước với bao nhiêu chuẩn bị.";
            case -1 -> "Nhìn chung, " + who + " khuyên bạn chậm lại một nhịp. Chưa phải là không được, "
                    + "mà là chưa nên dồn hết vào một lần.";
            default -> "Nhìn chung, " + who + " cho thấy gió xuôi và gió ngược đang thổi cùng lúc. "
                    + "Có chỗ nên đi tới, có chỗ nên giữ; điều quan trọng là đừng nhầm hai chỗ ấy với nhau.";
        });
        return text.toString();
    }

    /** @param said remarks already made in an earlier area, so none is repeated word for word */
    private static String area(List<NarrativeSignalItem> here, Set<String> said) {
        Map<String, List<NarrativeSignalItem>> byEngine = new LinkedHashMap<>();
        here.forEach(s -> byEngine.computeIfAbsent(s.engine(), k -> new ArrayList<>()).add(s));

        List<String> good = new ArrayList<>();
        List<String> wary = new ArrayList<>();
        List<String> level = new ArrayList<>();
        byEngine.forEach((engine, list) -> (switch (lean(list)) {
            case 1 -> good;
            case -1 -> wary;
            default -> level;
        }).add(engine));

        String label = label(here);
        StringBuilder text = new StringBuilder(label.equals("khác") ? "Về con người bạn: " : "Về " + label + ": ");
        if (byEngine.size() == 1) {
            text.append(!good.isEmpty() ? "chỗ này đang thuận."
                    : !wary.isEmpty() ? "chỗ này cần cẩn thận." : "chỗ này có cả hai mặt.");
        } else if (good.size() == byEngine.size()) {
            text.append("cả ").append(join(good)).append(" cùng nói thuận.")
                    .append(once(said, "Nhiều đường khác nhau mà dẫn về một chỗ, bạn có thể tin vào nó hơn bình thường."));
        } else if (wary.size() == byEngine.size()) {
            text.append("cả ").append(join(wary)).append(" cùng nhắc cẩn thận.")
                    .append(once(said, "Khi mấy môn cùng nhíu mày, đó là chỗ nên xem kỹ trước tiên."));
        } else {
            List<String> parts = new ArrayList<>();
            if (!good.isEmpty()) {
                parts.add(join(good) + " thấy thuận");
            }
            if (!wary.isEmpty()) {
                parts.add(join(wary) + " nhắc cẩn thận");
            }
            if (!level.isEmpty()) {
                parts.add(join(level) + " đứng giữa");
            }
            text.append(String.join(", ", parts)).append(".");
            if (!good.isEmpty() && !wary.isEmpty()) {
                text.append(once(said, difference(good, wary)));
            }
        }
        // One voice from each side is enough; the full readings are on the page.
        List<String> voices = byEngine.size() <= 2 ? List.copyOf(byEngine.keySet())
                : Stream.of(good, wary, level).filter(side -> !side.isEmpty()).map(side -> side.get(0)).limit(2).toList();
        voices.stream().map(byEngine::get)
                .map(list -> list.stream().filter(s -> s.meaning() != null)
                        .max(Comparator.comparingInt(HardDataNarrativeFallback::weight)).orElse(null))
                .filter(java.util.Objects::nonNull)
                .forEach(s -> text.append(" ").append(byEngine.size() == 1 ? "" : s.engine() + " nói: ")
                        .append(lean(byEngine.get(s.engine())) < 0 ? lastSentences(s.meaning())
                                : firstSentences(s.meaning())));
        return text.toString();
    }

    private static String once(Set<String> said, String remark) {
        return said.add(remark) ? " " + remark : "";
    }

    /** How to hold two answers at once: one speaks of the long road, the other of today. */
    private static String difference(List<String> good, List<String> wary) {
        boolean goodNow = good.stream().allMatch(HardDataNarrativeFallback::ofTheMoment);
        boolean waryNow = wary.stream().allMatch(HardDataNarrativeFallback::ofTheMoment);
        if (goodNow && !waryNow) {
            return "Hiểu thế này: lúc này đang có đà, nhưng về đường dài bạn cần giữ sức và giữ vốn.";
        }
        if (waryNow && !goodNow) {
            return "Hiểu thế này: nền của bạn tốt, chỉ là lúc này chưa phải lúc vội.";
        }
        return "Hai bên nhìn từ hai góc khác nhau, nên hãy lấy phần thuận làm hướng đi và phần nhắc nhở làm thắng xe.";
    }

    private static String closing(Map<Dimension, List<NarrativeSignalItem>> areas) {
        String best = null;
        String worst = null;
        for (List<NarrativeSignalItem> here : topical(areas).values()) {
            String label = label(here);
            int lean = lean(here);
            best = best == null && lean > 0 ? label : best;
            worst = worst == null && lean < 0 ? label : worst;
        }
        if (areas.containsKey(Dimension.OTHER)) {
            return "Việc nên làm: chọn một câu trong phần luận bên dưới mà bạn thấy đúng nhất, "
                    + "rồi đổi một thói quen nhỏ theo nó trong hai tuần.";
        }
        if (best != null && worst != null) {
            return "Việc nên làm: dồn sức vào " + best + " trước, vì đó là chỗ đang có đà. Với " + worst
                    + ", đặt một giới hạn rõ ràng ngay tuần này: tối đa bao nhiêu tiền, bao nhiêu thời gian, "
                    + "và khi nào thì dừng.";
        }
        if (best != null) {
            return "Việc nên làm: chọn một bước nhỏ về " + best + " và làm trong bảy ngày tới. "
                    + "Lúc thuận mà để trôi thì cũng như chưa từng có.";
        }
        if (worst != null) {
            return "Việc nên làm: khoan quyết chuyện lớn về " + worst + ". Viết ra điều tệ nhất có thể xảy ra và cách "
                    + "bạn sẽ xoay xở; khi trả lời được rồi, hãy tính bước kế tiếp.";
        }
        return "Việc nên làm: thử ở quy mô nhỏ trước, đặt một mốc để nhìn lại, rồi mới quyết có đi tiếp hay không.";
    }

    /** What was asked about, plus what a cast says of the question; the year alone only when nothing else spoke. */
    private static Map<Dimension, List<NarrativeSignalItem>> topical(Map<Dimension, List<NarrativeSignalItem>> areas) {
        Map<Dimension, List<NarrativeSignalItem>> topic = new LinkedHashMap<>(areas);
        topic.replaceAll((d, here) -> !PRESENT.contains(d) ? here
                : here.stream().filter(s -> ofTheMoment(s.engine())).toList());
        topic.values().removeIf(List::isEmpty);
        return topic.isEmpty() ? areas : topic;
    }

    private static String label(List<NarrativeSignalItem> here) {
        return here.get(0).dimension() == Dimension.DECISION ? "chuyện trước mắt"
                : here.get(0).dimensionLabelVi().split(" - ")[0].toLowerCase(Locale.ROOT);
    }

    /** 1 favourable, -1 cautious, 0 mixed; a side needs a clear margin, not a single vote. */
    private static int lean(List<NarrativeSignalItem> signals) {
        int score = 0;
        int total = 0;
        // Same rule as FusionEngine: LOW speaks only when nobody better placed did.
        boolean outranked = signals.stream().anyMatch(s -> s.applicability() != Applicability.LOW);
        for (NarrativeSignalItem s : signals) {
            if (outranked && s.applicability() == Applicability.LOW && !s.critical()) {
                continue;
            }
            int weight = weight(s);
            total += weight;
            score += s.polarity() == Polarity.SUPPORT ? weight : s.polarity() == Polarity.NEUTRAL ? 0 : -weight;
        }
        return score * 4 > total ? 1 : score * 4 < -total ? -1 : 0;
    }

    private static int weight(NarrativeSignalItem s) {
        return (s.critical() ? 3 : 0) + switch (s.strength()) {
            case STRONG -> 3;
            case MEDIUM -> 2;
            case WEAK -> 1;
        };
    }

    private static boolean ofTheMoment(String engine) {
        return OF_THE_MOMENT.contains(engine.toLowerCase(Locale.ROOT));
    }

    private static String join(List<String> names) {
        return String.join(", ", names);
    }

    /** The full text is on the page below; two sentences are enough to weave in. */
    private static String firstSentences(String text) {
        String[] sentences = text.split("(?<=[.!?])\\s+", 3);
        return sentences.length < 3 ? text : sentences[0] + " " + sentences[1];
    }

    /** Authored passages end on the catch and the advice, which is what a cautious voice should say. */
    private static String lastSentences(String text) {
        String[] sentences = text.split("(?<=[.!?])\\s+");
        return sentences.length < 3 ? text
                : sentences[sentences.length - 2] + " " + sentences[sentences.length - 1];
    }

    private static String renderSignal(NarrativeSignalItem signal) {
        StringBuilder line = new StringBuilder(signal.engine());
        if (signal.title() != null) {
            line.append(" — ").append(signal.title());
        }
        line.append(": ").append(signal.dimensionLabelVi())
                .append(" - ").append(signal.polarityLabelVi())
                .append(" (").append(signal.strengthLabelVi())
                .append(signal.critical() ? ", đáng chú ý" : "").append(")");
        if (signal.meaning() != null) {
            line.append(" — ").append(signal.meaning());
        }
        return line.toString();
    }
}
