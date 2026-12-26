package io.destinyos.engines.tarot;

import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.reading.Reading;
import io.destinyos.core.signal.Dimension;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Turns a drawn spread into prose: the spread as a whole, each card in its place, then each life area. */
final class TarotReadingWriter {

    static final String BASIS = "Luận theo bộ Rider-Waite-Smith và sách The Pictorial Key to the Tarot "
            + "của A. E. Waite, lá ngược đọc riêng với lá xuôi.";

    /** A ten-card spread would otherwise repeat every life area ten times. */
    private static final int CARDS_PER_AREA = 4;

    private record Place(String name, String lead) {
    }

    private static final Map<String, Place> PLACES = Map.ofEntries(
            Map.entry("PAST", new Place("Quá khứ", "Đây là phần đã qua, thứ vẫn còn để lại dấu tay trên chuyện hôm nay.")),
            Map.entry("PRESENT", new Place("Hiện tại", "Đây là chỗ bạn đang đứng, ngay lúc này.")),
            Map.entry("FUTURE", new Place("Sắp tới", "Đây là hướng mọi thứ đang nghiêng về nếu bạn cứ đi như hiện nay.")),
            Map.entry("CHOICE_A", new Place("Lựa chọn A", "Đây là không khí của con đường thứ nhất.")),
            Map.entry("CHOICE_B", new Place("Lựa chọn B", "Đây là không khí của con đường thứ hai.")),
            Map.entry("SITUATION", new Place("Tình huống", "Lá này tả lại chuyện bạn đang ở trong đó.")),
            Map.entry("CHALLENGE", new Place("Thử thách", "Lá này chỉ vào chỗ khó, thứ đang kéo bạn lại.")),
            Map.entry("ADVICE", new Place("Lời khuyên", "Lá này là lời nhắn dành cho bạn.")),
            Map.entry("OBSTACLE", new Place("Chướng ngại", "Đây là hòn đá nằm giữa đường.")),
            Map.entry("SUPPORT", new Place("Điểm tựa", "Đây là thứ đang đỡ lưng bạn, kể cả khi bạn chưa để ý.")),
            Map.entry("ACTION", new Place("Việc nên làm", "Lá này gợi ý cách ra tay.")),
            Map.entry("TENDENCY", new Place("Xu hướng", "Đây là hướng câu chuyện đang trôi tới.")),
            Map.entry("SIGNIFICATOR", new Place("Cốt lõi sự việc", "Lá giữa bàn, trái tim của câu chuyện.")),
            Map.entry("CROSSING", new Place("Thứ bắt chéo", "Lá nằm ngang này là lực đang chặn hoặc đang thử bạn.")),
            Map.entry("FOUNDATION", new Place("Gốc rễ", "Lá này nằm dưới cùng, nơi chuyện bắt đầu mà ít ai nhìn xuống.")),
            Map.entry("RECENT_PAST", new Place("Vừa qua", "Đây là điều vừa mới khép lại, hoặc đang khép.")),
            Map.entry("CROWN", new Place("Điều bạn hướng tới", "Lá trên đỉnh là điều bạn mong, hoặc điều tốt nhất có thể đạt được lúc này.")),
            Map.entry("NEAR_FUTURE", new Place("Sắp tới", "Đây là thứ sẽ gõ cửa trước tiên.")),
            Map.entry("SELF", new Place("Chính bạn", "Lá này soi cách bạn đang nhìn bản thân trong chuyện này.")),
            Map.entry("ENVIRONMENT", new Place("Người xung quanh", "Đây là không khí quanh bạn: gia đình, bạn bè, đồng nghiệp.")),
            Map.entry("HOPES_FEARS", new Place("Mong và sợ", "Điều ta mong và điều ta sợ thường ở chung một phòng. Lá này mở cửa phòng ấy.")),
            Map.entry("OUTCOME", new Place("Kết quả đang hình thành", "Lá cuối cho thấy câu chuyện sẽ về đâu nếu không có gì đổi khác.")));

    private TarotReadingWriter() {
    }

    static Evidence write(List<TarotCardDraw> draws) {
        String cards = draws.stream().map(TarotReadingWriter::cardName).collect(Collectors.joining(", "));
        Reading reading = new Reading(cards, BASIS)
                .section("LA_BAI", "Nhìn cả trải bài", Dimension.OTHER, overview(draws));
        for (int i = 0; i < draws.size(); i++) {
            TarotCardDraw d = draws.get(i);
            Place place = PLACES.getOrDefault(d.position(), new Place("Lá thứ " + (i + 1), ""));
            String general = side(d).general();
            reading.section("LA_BAI", place.name() + ": " + cardName(d), Dimension.OTHER,
                    place.lead().isEmpty() ? general : place.lead() + " " + general);
        }
        area(reading, draws, "Sự nghiệp", Dimension.CAREER, TarotCardMeaning.Side::career);
        area(reading, draws, "Tiền bạc", Dimension.FINANCE, TarotCardMeaning.Side::finance);
        area(reading, draws, "Tình cảm", Dimension.RELATIONSHIP, TarotCardMeaning.Side::relationship);
        area(reading, draws, "Nếu bạn đang phải quyết định", Dimension.DECISION, TarotCardMeaning.Side::decision);
        return reading.toEvidence(TarotEngine.ENGINE_ID, "Rider-Waite-Smith", TarotCardMeanings.CONTENT_VERSION);
    }

    private static void area(Reading reading, List<TarotCardDraw> draws, String title, Dimension dimension,
                             Function<TarotCardMeaning.Side, String> text) {
        List<TarotCardDraw> weightiest = draws.stream()
                .sorted(Comparator.comparingInt(TarotReadingWriter::weight).reversed())
                .limit(CARDS_PER_AREA).toList();
        reading.section("LA_BAI", title, dimension, draws.stream().filter(weightiest::contains)
                .map(d -> cardName(d) + ". " + text.apply(side(d))).toList());
    }

    private static int weight(TarotCardDraw d) {
        return d.card().arcana() == TarotArcana.MAJOR ? 2 : d.card().isCourtCard() ? 1 : 0;
    }

    private static List<String> overview(List<TarotCardDraw> draws) {
        int n = draws.size();
        if (n < 3) {
            return List.of();
        }
        List<String> texts = new ArrayList<>();
        long majors = draws.stream().filter(d -> d.card().arcana() == TarotArcana.MAJOR).count();
        if (majors * 2 >= n) {
            texts.add("Có tới " + majors + " trên " + n + " lá thuộc Ẩn Chính. Chuyện bạn hỏi lớn hơn vẻ ngoài "
                    + "của nó: nó chạm vào một khúc rẽ, một bài học đã lặp lại vài lần. Đừng vội giải quyết cho xong, "
                    + "hãy hỏi vì sao nó tới đúng lúc này.");
        } else if (majors == 0) {
            texts.add("Không có lá Ẩn Chính nào. Chuyện này nằm trong tầm tay bạn, gồm những việc làm được trong tuần, "
                    + "trong tháng. Đổi vài thói quen nhỏ là cục diện đã khác.");
        }
        draws.stream().filter(d -> d.card().suit() != null)
                .collect(Collectors.groupingBy(d -> d.card().suit(), Collectors.counting()))
                .entrySet().stream().filter(e -> e.getValue() >= 2 && e.getValue() * 2 >= n)
                .min(Map.Entry.comparingByKey())
                .ifPresent(e -> texts.add(suitText(e.getKey())));
        long reversed = draws.stream().filter(d -> d.orientation() == TarotOrientation.REVERSED).count();
        if (reversed * 2 > n) {
            texts.add("Lá ngược chiếm " + reversed + " trên " + n + ". Năng lượng đang bị nghẹn ở đâu đó: việc định làm "
                    + "mà chưa làm, lời muốn nói mà còn nuốt lại. Gỡ một nút trước, các nút sau sẽ lỏng theo.");
        } else if (reversed == 0) {
            texts.add("Mọi lá đều đứng xuôi. Câu chuyện chảy khá thông, bạn ít phải đoán ý; phần còn lại là chịu làm.");
        }
        if (texts.isEmpty()) {
            texts.add("Trải bài này khá cân: có việc lớn lẫn việc thường ngày, có chỗ thông và chỗ vướng. "
                    + "Hãy đọc các lá như một câu chuyện nối nhau, đừng bám riêng vào một lá làm bạn thích hay sợ.");
        }
        return texts;
    }

    private static String suitText(TarotSuit suit) {
        return switch (suit) {
            case WANDS -> "Chất Gậy áp đảo, cả bàn có mùi lửa. Bạn có thừa hứng khởi và cũng dễ cháy hết củi sớm. "
                    + "Chọn một việc để đốt cho sáng.";
            case CUPS -> "Chất Cốc tràn khắp trải bài. Chuyện này được quyết bằng cảm xúc nhiều hơn lý lẽ, "
                    + "dù bạn hỏi về việc gì. Gọi đúng tên điều mình cảm thấy đã là nửa đường.";
            case SWORDS -> "Chất Kiếm dày đặc: đầu óc bạn đang làm việc quá giờ. Có lời cần nói thẳng, có sự thật cần nhìn, "
                    + "và cũng có những kịch bản xấu chỉ tồn tại trong đầu lúc nửa đêm.";
            case PENTACLES -> "Chất Tiền chiếm phần lớn. Câu trả lời nằm ở những thứ sờ được: tiền, thời gian, sức lực, "
                    + "việc làm đều mỗi ngày. Mở sổ ra trước, rồi hãy mở lòng.";
        };
    }

    private static TarotCardMeaning.Side side(TarotCardDraw d) {
        return d.card().meaning().side(d.orientation());
    }

    private static String cardName(TarotCardDraw d) {
        return d.card().name() + (d.orientation() == TarotOrientation.REVERSED ? " (ngược)" : "");
    }
}
