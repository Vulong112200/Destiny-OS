package io.destinyos.engines.ziwei;

import io.destinyos.calendar.FiveElement;
import java.util.List;

/** Vietnamese words for a chart; engines may not depend on destiny-i18n. */
final class Names {

    private Names() {
    }

    static String stem(int oneBased) {
        return List.of("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
                .get(oneBased - 1);
    }

    static String branch(int oneBased) {
        return List.of("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
                .get(oneBased - 1);
    }

    static String element(FiveElement e) {
        return switch (e) {
            case WOOD -> "Mộc";
            case FIRE -> "Hỏa";
            case EARTH -> "Thổ";
            case METAL -> "Kim";
            case WATER -> "Thủy";
        };
    }

    static String elementKey(FiveElement e) {
        return switch (e) {
            case WOOD -> "MOC";
            case FIRE -> "HOA";
            case EARTH -> "THO";
            case METAL -> "KIM";
            case WATER -> "THUY";
        };
    }

    static String cuc(ZiweiChart chart) {
        return element(chart.cuc()) + List.of(" nhị", " tam", " tứ", " ngũ", " lục")
                .get(chart.cucNumber() - 2) + " cục";
    }

    static String brightness(String letter) {
        return switch (letter) {
            case "M" -> "Miếu";
            case "V" -> "Vượng";
            case "D" -> "Đắc";
            case "B" -> "Bình";
            default -> "Hãm";
        };
    }

    static String transform(String key) {
        return switch (key) {
            case "LOC" -> "Hóa Lộc";
            case "QUYEN" -> "Hóa Quyền";
            case "KHOA" -> "Hóa Khoa";
            default -> "Hóa Kỵ";
        };
    }
}
