# Nguồn dữ liệu của Destiny OS

File này trả lời hai câu hỏi: dữ liệu và quy tắc của từng hệ lấy từ đâu, và chứng cứ chắc đến mức nào. Nội dung tổng hợp từ code và lịch sử repo tại commit `64a6ca7`, cập nhật ngày 2026-12-26 cho Bát Tự, Tử Vi, Thần số học và Tarot.

Danh sách phương pháp và trạng thái mà ứng dụng dùng khi chạy nằm ở [MethodologyRegistrySeeder.java](destiny-persistence/src/main/java/io/destinyos/persistence/registry/MethodologyRegistrySeeder.java).

**Mức chứng cứ**

| Mức | Nghĩa |
|---|---|
| Trích trực tiếp | Lấy từ sách, bộ dữ liệu hoặc văn bản có tên |
| Đối chiếu nhiều nguồn | Từ hai nguồn trở lên khớp nhau, hoặc được kiểm bằng ví dụ công bố bên ngoài |
| Dự án tự soạn | Dự án viết theo truyền thống chung, không trích dẫn từng mục |
| Chưa có nguồn | Chưa đủ căn cứ, hệ thống không tính |

## Nguồn theo từng hệ

### Lịch Việt Nam và Can Chi (`CALENDAR_VN_TRADITIONAL`)

| Phần | Nguồn | Mức | Trong code |
|---|---|---|---|
| Điểm sóc, kinh độ Mặt Trời, tiết khí | Jean Meeus, *Astronomical Algorithms* (1998) | Đối chiếu nhiều nguồn: [vanng822/amlich](https://github.com/vanng822/amlich), Mô đun Âm lịch của Wikipedia tiếng Việt, bảng của Hồ Ngọc Đức | [NewMoon.java](destiny-calendar/src/main/java/io/destinyos/calendar/NewMoon.java), [SolarPosition.java](destiny-calendar/src/main/java/io/destinyos/calendar/SolarPosition.java) |
| Tháng nhuận | *Explanatory Supplement to the Astronomical Almanac*, trích qua trang [quy tắc tính lịch](https://www.xemamlich.uhm.vn/calrules_en.html) | Đối chiếu nhiều nguồn | [LunarCalendar.java](destiny-calendar/src/main/java/io/destinyos/calendar/LunarCalendar.java) |
| Múi giờ lịch sử | Công Báo Việt Nam, dẫn qua Wikipedia tiếng Việt | Nguồn thứ cấp; văn bản gốc chưa được đối chiếu | [HistoricalTimezoneRuleTable.java](destiny-calendar/src/main/java/io/destinyos/calendar/HistoricalTimezoneRuleTable.java) |
| Giờ Tý bắt đầu 23:00 | Quy ước Tử Bình phổ biến, chủ dự án chọn | Nhiều nguồn thứ cấp, không có cổ thư gốc | [ZiHourBoundaryPolicy.java](destiny-calendar/src/main/java/io/destinyos/calendar/ZiHourBoundaryPolicy.java) |
| Tàng Can | 4thuman.com, imperialharvest.com | Đối chiếu nhiều nguồn; thứ tự can phụ của Sửu và Tỵ còn khác nhau | [HiddenStems.java](destiny-calendar/src/main/java/io/destinyos/calendar/HiddenStems.java) |

Code lịch được viết độc lập. Hai bản cài đặt cộng đồng chỉ dùng để đối chiếu kết quả.

### Bát Tự (`BAZI_TUBINH_CHART`, `BAZI_DAY_MASTER_STRENGTH_TVH`, `BAZI_DUNG_THAN_TVH`, `BAZI`)

| Phần | Nguồn | Mức | Trong code |
|---|---|---|---|
| Tứ Trụ | Can Chi ở trên; bảng công bố của smxs.com và k366.com | Đối chiếu nhiều nguồn | [BaziPillarResolver.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/BaziPillarResolver.java) |
| Thập Thần | phongthuykhaitoan.com, oracleeast.com, bazi-web.com | Đối chiếu nhiều nguồn | [TenGod.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/TenGod.java) |
| Đại Vận | Ví dụ có đáp án của btime.com, k366.com, chanweitang.com | Đối chiếu nhiều nguồn | [LuckCycleResolver.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/LuckCycleResolver.java) |
| Cường độ Nhật Chủ | Thiệu Vĩ Hoa & Trần Viên, *Dự đoán theo Tứ trụ*, chương 11, tr.331-356 | Trích trực tiếp, một trường phái | [DayMasterStrengthResolver.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/DayMasterStrengthResolver.java) |
| Dụng Thần | Cùng sách, chương 11 mục IV, tr.378-381 | Trích trực tiếp, một trường phái. Hai ca sách không nói: Thiên Ấn dùng quy tắc của Chính Ấn, Tài nhược lấy Tỉ Kiếp rồi tới Ấn, là do dự án chọn | [BaziDungThanResolver.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/BaziDungThanResolver.java) |
| Điều Hầu | [窮通寶鑑](https://zh.wikisource.org/wiki/穷通宝鉴) | Trích từ bản Wikisource. Tháng nào bản này thiếu thì dùng quy tắc chung: đông cần Hỏa, hạ cần Thủy | Như trên |
| Lục Xung làm yếu chi | Trừ 1/3 độ của hai chi xung | Dự án ước lượng | [DayMasterStrengthResolver.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/DayMasterStrengthResolver.java) |
| Báo "gần ranh giới vượng/nhược" | Khi cách ngưỡng 40% không quá 3 điểm | Dự án tự đặt biên độ, không có nguồn. Chỉ thêm một lời nhắc, không đổi kết quả | [BaziReadingWriter.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/BaziReadingWriter.java) |
| Lưu Niên, mười hai tháng, sáu thần sát | Quy tắc phổ biến | Dự án chọn theo cách dùng chung, không trích dẫn từng mục | [BaziOutlook.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/BaziOutlook.java) |
| Lời luận, câu chốt | | Dự án tự soạn, có dùng AI | [bazi.txt](destiny-engine-bazi/src/main/resources/content/bazi.txt), [bazi-tru.txt](destiny-engine-bazi/src/main/resources/content/bazi-tru.txt), [bazi-van.txt](destiny-engine-bazi/src/main/resources/content/bazi-van.txt), [bazi-doi.txt](destiny-engine-bazi/src/main/resources/content/bazi-doi.txt) |
| Trụ năm, tháng, giờ ứng với tuổi nhỏ, quãng trẻ, quãng sau; Tài chỉ cha, Ấn chỉ mẹ; địa chi nghiêng về nửa sau của Đại Vận | Quy ước phổ biến | Dự án chọn theo cách dùng chung, không trích dẫn từng mục | [BaziReadingWriter.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/BaziReadingWriter.java) |
| Thập Thần "có nhiều" | Từ ba lần trở lên, đếm can lộ và tàng can | Dự án tự đặt ngưỡng, không có nguồn. Chỉ chọn lời luận, không đổi kết quả | [BaziReadingWriter.java](destiny-engine-bazi/src/main/java/io/destinyos/engines/bazi/BaziReadingWriter.java) |

Khi so với 10 lá số mẫu ở chương 23 của sách, phần Dụng Thần khớp 6 và lệch 4. Lý do của từng ca nằm trong [BaziDungThanResolverGoldenTest.java](destiny-engine-bazi/src/test/java/io/destinyos/engines/bazi/BaziDungThanResolverGoldenTest.java).

### Tử Vi (`ZIWEI`)

| Phần | Nguồn | Mức | Trong code |
|---|---|---|---|
| An sao, Cục, Tứ Hóa, miếu hãm, Đại Hạn, Tiểu Hạn | Phái Thiên Lương, qua mã nguồn [doanguyen/lasotuvi](https://github.com/doanguyen/lasotuvi) | Viết lại bằng Java theo quy tắc của mã nguồn này; 500 lá số ngẫu nhiên trùng vị trí sao. Khi so, tên hai sao Thai và Dưỡng của `lasotuvi` được đổi chỗ cho nhau | [ZiweiCalculator.java](destiny-engine-ziwei/src/main/java/io/destinyos/engines/ziwei/ZiweiCalculator.java), [MajorStar.java](destiny-engine-ziwei/src/main/java/io/destinyos/engines/ziwei/MajorStar.java) |
| Đối chiếu độc lập | [SylarLong/iztro](https://github.com/SylarLong/iztro) | Chỉ lệch ở chỗ khác trường phái: Thiên Khôi/Thiên Việt, Hỏa Tinh/Linh Tinh, Tứ Hóa của can Canh (Khoa, Kỵ) và can Nhâm (Khoa). Các chỗ này theo Thiên Lương | |
| Mười hai tháng âm (an 斗君 từ cung Thái Tuế của năm) | [紫微斗數全書](https://zh.wikisource.org/zh-hant/紫微斗數全書/全覽): "於流年太歲宮起正月逆至本生月，又從本生月起子順數至本生時安斗君" | Trích từ bản Wikisource, một nguồn | [ZiweiChart.java](destiny-engine-ziwei/src/main/java/io/destinyos/engines/ziwei/ZiweiChart.java) |
| 12 cách cục | Cùng sách: 紫府朝垣, 府相朝垣, 七殺破軍宜出外, 機月同梁作吏人, 巨日同宮, 日月守不如照合, 七殺寅申子午, 貪狼遇火, 貪武墓中居, 左右夾命, 祿馬交馳, 科權祿拱 | Trích từ bản Wikisource. Hai chỗ dự án đọc khác sách: Cơ Nguyệt Đồng Lương không đòi Mệnh ở Dần hoặc Thân; Tham Hỏa đòi hai sao cùng cung Mệnh | [ZiweiReadingWriter.java](destiny-engine-ziwei/src/main/java/io/destinyos/engines/ziwei/ZiweiReadingWriter.java) |
| Cân thuận và khó của một cung | Độ sáng chính tinh, sáu cát tinh, Lộc Tồn, sáu sát tinh, Tứ Hóa; ba cung chiếu gộp thành một tiếng nói; Tuần hoặc Triệt làm nhẹ đi một bậc | Dự án tự đặt cách đếm, mọi sao nặng như nhau | Như trên |
| Lời luận 12 cung, hạn và cách cục | | Dự án tự soạn, có dùng AI | [ziwei-a.txt](destiny-engine-ziwei/src/main/resources/content/ziwei-a.txt), [ziwei-b.txt](destiny-engine-ziwei/src/main/resources/content/ziwei-b.txt), [ziwei-c.txt](destiny-engine-ziwei/src/main/resources/content/ziwei-c.txt), [ziwei-d.txt](destiny-engine-ziwei/src/main/resources/content/ziwei-d.txt), [ziwei-e.txt](destiny-engine-ziwei/src/main/resources/content/ziwei-e.txt), [ziwei-f.txt](destiny-engine-ziwei/src/main/resources/content/ziwei-f.txt) |
| Biệt hiệu và biểu tượng của 14 chính tinh, 10 Nhật Chủ | | Dự án tự đặt và tự vẽ. Cách trình bày thành sách lấy ý từ tuvinguyenthuy.vn, không chép chữ hay hình của họ | [ChanDung.tsx](destiny-web/src/components/icons/ChanDung.tsx) |

Tháng nhuận tính theo chính số của tháng đó, giống `lasotuvi`.

### Chiêm tinh phương Tây (`WESTERN_ASTROLOGY_CHART_ANGLES`, `WESTERN_ASTROLOGY_PLANETS_VSOP87_ELP2000`, `WESTERN_ASTROLOGY_ASPECTS_MODERN_FLAT_ORB`, `WESTERN_ASTROLOGY`)

| Phần | Nguồn | Mức | Trong code |
|---|---|---|---|
| Giờ sao, độ nghiêng hoàng đạo | Meeus (1998), công thức 12.4 và 22.2 | Trích trực tiếp, kiểm bằng ví dụ trong sách | [SiderealTime.java](destiny-engine-astrology/src/main/java/io/destinyos/engines/astrology/SiderealTime.java), [ObliquityOfEcliptic.java](destiny-engine-astrology/src/main/java/io/destinyos/engines/astrology/ObliquityOfEcliptic.java) |
| Thiên Đỉnh, Cung Mọc | Dự án suy lại từ hình học đường chân trời, vì hai nguồn web lệch nhau 180° | Kiểm bằng hai trường hợp số độc lập | [ChartAngles.java](destiny-engine-astrology/src/main/java/io/destinyos/engines/astrology/ChartAngles.java) |
| Bảy hành tinh | VSOP87 (Bretagnon & Francou 1988) | Trích trực tiếp, đối chiếu JPL Horizons (DE441) | [Vsop87PlanetPosition.java](destiny-engine-astrology/src/main/java/io/destinyos/engines/astrology/Vsop87PlanetPosition.java) |
| Mặt Trăng | ELP2000-82B (Chapront-Touzé & Chapront 1983/1988) | Trích trực tiếp, đối chiếu JPL Horizons (DE441) | [Elp2000MoonPosition.java](destiny-engine-astrology/src/main/java/io/destinyos/engines/astrology/Elp2000MoonPosition.java) |
| Góc chiếu và orb | Sakoian & Acker, *The Astrologer's Handbook* (1973), nới rộng khi có Mặt Trời hoặc Mặt Trăng | Quy ước do chủ dự án chọn | [AspectType.java](destiny-engine-astrology/src/main/java/io/destinyos/engines/astrology/AspectType.java) |
| Lời luận hành tinh theo cung, theo Nhà, và góc chiếu | | Dự án tự soạn, có dùng AI | [astrology-cung.txt](destiny-engine-astrology/src/main/resources/content/astrology-cung.txt), [astrology-nha.txt](destiny-engine-astrology/src/main/resources/content/astrology-nha.txt), [astrology-goc.txt](destiny-engine-astrology/src/main/resources/content/astrology-goc.txt) |
| Lời giải cung và nhà | Bản nháp nội bộ của dự án | Dự án tự soạn | [AstrologyMeanings.java](destiny-engine-astrology/src/main/java/io/destinyos/engines/astrology/AstrologyMeanings.java) |

### Kinh Dịch và Mai Hoa (`ICHING_HEXAGRAM_CASTING`, `ICHING_HEXAGRAM_JUDGMENT_NGOTATTO`, `ICHING_CAT_HUNG_LEXICAL`, `ICHING_HAO_LAM_CHU_NGUYENHIENLE`, `ICHING`, `MAIHOA`)

| Phần | Nguồn | Mức | Trong code |
|---|---|---|---|
| Tám quẻ đơn, 64 quẻ, Tam Tiền, Thi Thảo | 說卦傳, 繫辭上傳, thứ tự Văn Vương | Đối chiếu nhiều nguồn và kiểm bằng cấu trúc | [HexagramTable.java](destiny-engine-iching/src/main/java/io/destinyos/engines/iching/HexagramTable.java), [YarrowCasting.java](destiny-engine-iching/src/main/java/io/destinyos/engines/iching/YarrowCasting.java) |
| Gieo quẻ Mai Hoa | 梅花易數 quyển 1 | Trích trực tiếp; quy ước "dư 0 là hào 6" do dự án chọn | [MaiHoaCasting.java](destiny-engine-iching/src/main/java/io/destinyos/engines/iching/MaiHoaCasting.java) |
| Hán văn quẻ từ, hào từ | 周易 trên zh.wikisource.org | Trích trực tiếp; mới có quẻ 1-8 được đối chiếu nguồn thứ hai | [HexagramJudgments.java](destiny-engine-iching/src/main/java/io/destinyos/engines/iching/HexagramJudgments.java), [LineJudgment.java](destiny-engine-iching/src/main/java/io/destinyos/engines/iching/LineJudgment.java) |
| Dịch âm, dịch nghĩa | Ngô Tất Tố, *Kinh Dịch Trọn Bộ*, NXB Văn Học | Trích trực tiếp, có số trang; chưa ai đọc kiểm bản dịch | Như trên |
| Cát/hung | Nguyễn Hiến Lê, *Kinh Dịch - Đạo Của Người Quân Tử*, tr.92 | Năm chữ trích trực tiếp; mười dạng ghép do dự án suy ra | [CatHungLexicon.java](destiny-engine-iching/src/main/java/io/destinyos/engines/iching/CatHungLexicon.java) |
| Hào làm chủ | Cùng sách, tr.101-103 | Trích trực tiếp | [HaoLamChu.java](destiny-engine-iching/src/main/java/io/destinyos/engines/iching/HaoLamChu.java) |
| Lời luận 64 quẻ bằng lời thường | | Dự án tự soạn, có dùng AI | [iching.txt](destiny-engine-iching/src/main/resources/content/iching.txt) |

### Phong Thủy Bát Trạch (`FENGSHUI_KUA`)

| Phần | Nguồn | Mức | Trong code |
|---|---|---|---|
| Cung phi | hoc.kabala.vn, nguyenthehoa.com, wofs.com, fengshuimall.com | Đối chiếu nhiều nguồn | [KuaNumber.java](destiny-engine-fengshui/src/main/java/io/destinyos/engines/fengshui/KuaNumber.java) |
| Bảng tám hướng | Quy tắc biến hào 八宅歌訣 / Bát Biến Du Niên (sina, zhihu, lyhocphuongdong.vn) | Suy ra từ quy tắc, khớp 60/64 ô với bảng của masterseanchan.com và 8/8 với nguyenthehoa.com | [BatTrachTable.java](destiny-engine-fengshui/src/main/java/io/destinyos/engines/fengshui/BatTrachTable.java) |
| Lĩnh vực đời sống | kasai.com.vn, xaydung365.com.vn, nguyenthehoa.com | Dự án tự gán, dựa trên mô tả của các trang này | [BatTrachMeanings.java](destiny-engine-fengshui/src/main/java/io/destinyos/engines/fengshui/BatTrachMeanings.java) |
| Lời giải hiển thị | Bản nháp nội bộ của dự án | Dự án tự soạn | [BatTrachRelationMeanings.java](destiny-engine-fengshui/src/main/java/io/destinyos/engines/fengshui/BatTrachRelationMeanings.java) |
| Bài luận cung phi và tám hướng | | Dự án tự soạn, có dùng AI | [battrach.txt](destiny-engine-fengshui/src/main/resources/content/battrach.txt) |

### Tarot (`TAROT_RWS`)

| Phần | Nguồn | Mức | Trong code |
|---|---|---|---|
| Cấu trúc 78 lá | Bộ Rider-Waite-Smith | Dữ kiện cấu trúc | [TarotDeck.java](destiny-engine-tarot/src/main/java/io/destinyos/engines/tarot/TarotDeck.java) |
| Lời giải tiếng Việt, riêng cho lá xuôi và lá ngược | Nghĩa gốc theo A.E. Waite, *Pictorial Key to the Tarot* (1910), bản en.wikisource.org | Dự án tự soạn, có dùng AI | [content/](destiny-engine-tarot/src/main/resources/content/) |

### Thần số học (`NUMEROLOGY_PYTHAGOREAN`)

| Phần | Nguồn | Mức | Trong code |
|---|---|---|---|
| Bảng chữ cái, cách rút gọn | Bảng Pythagoras chuẩn; ví dụ có đáp án từ nguồn ngoài | Đối chiếu nhiều nguồn; repo không ghi tên hết các nguồn | [PythagoreanLetterTable.java](destiny-engine-numerology/src/main/java/io/destinyos/engines/numerology/PythagoreanLetterTable.java) |
| Bỏ dấu tên tiếng Việt | Unicode NFD, thay riêng `đ/Đ` | Quy tắc kỹ thuật kiểm được; Y là nguyên âm khi không đứng cạnh nguyên âm khác, là một trong nhiều quy tắc đang dùng ở Việt Nam | [VietnameseNameNormalizer.java](destiny-engine-numerology/src/main/java/io/destinyos/engines/numerology/VietnameseNameNormalizer.java) |
| Lời giải các số, năm cá nhân, đỉnh cao | Theo truyền thống Pythagoras chung | Dự án tự soạn, có dùng AI | [numerology.txt](destiny-engine-numerology/src/main/resources/content/numerology.txt), [numerology-vong.txt](destiny-engine-numerology/src/main/resources/content/numerology-vong.txt) |

## Xem hai người

| Phần | Nguồn | Ghi chú | File |
|---|---|---|---|
| Lục Hợp, Tam Hợp, Lục Xung, Ngũ Hợp, sinh khắc | Bảng phổ thông, các nguồn dự án đã đối chiếu đều ghi giống nhau | Chưa xét Hình, Hại (R20) | [Compatibility.java](destiny-scenario/src/main/java/io/destinyos/scenario/compat/Compatibility.java) |
| Cung phi gặp cung phi | Bảng Bát Biến Du Niên của phần Bát Trạch (R7) | | cùng file |
| Ba nhóm số 1-5-7, 2-4-8, 3-6-9 và bốn nguyên tố | Kiến thức nền phổ biến, không gắn với một tác giả | | cùng file |
| Mức nặng nhẹ, ngưỡng kết luận, mục nên đọc trước | | Lựa chọn của dự án | cùng file |
| Lời luận | | Dự án tự soạn, có dùng AI | [tuong-hop.txt](destiny-scenario/src/main/resources/content/tuong-hop.txt) |

## Dữ liệu của bên thứ ba đi kèm repo

Cột cuối chỉ ghi lại điều repo đã nêu, không phải kết luận pháp lý.

| Dữ liệu | Vị trí | Xuất xứ | Giấy phép theo ghi chép trong repo |
|---|---|---|---|
| VSOP87 | [vsop87/](destiny-engine-astrology/src/main/resources/vsop87/) | Gói [Sun Position (VSOP87)](https://www.mathworks.com/matlabcentral/fileexchange/77248-sun-position-vsop87) v2.0.0 của Meysam Mahooti, chuyển sang CSV | BSD-3-Clause. **Chưa kèm nguyên văn giấy phép** |
| ELP2000-82B | [elp2000/](destiny-engine-astrology/src/main/resources/elp2000/) | IMCCE, `ftp://ftp.imcce.fr/pub/ephem/moon/elp82b/`, chuyển sang CSV và lược bớt các số hạng rất nhỏ ở 12 bảng nhiễu hành tinh lớn nhất | Chưa ghi |
| Ảnh 78 lá Tarot | [tarot/](destiny-web/public/tarot/) | Bản scan bộ bài 1909, Wikimedia Commons | Phạm vi công cộng; chưa lưu link từng ảnh |
| Hán văn 周易 | Các lớp Kinh Dịch ở trên | zh.wikisource.org | Chưa ghi điều khoản của bản số hóa |
| Bản dịch Ngô Tất Tố | Các lớp Kinh Dịch ở trên | Bản số hóa khoahoctamlinh.vn | Phạm vi công cộng tại Việt Nam từ 2005 (tác giả mất năm 1954) |
| Quy tắc an sao Tử Vi | [destiny-engine-ziwei/](destiny-engine-ziwei/) | Viết lại từ doanguyen/lasotuvi | MIT, © 2016 doanguyen |
| Tọa độ 34 tỉnh, thành | [vnProvinces.ts](destiny-web/src/lib/vnProvinces.ts) | Tọa độ gần đúng của trung tâm hành chính | Chưa ghi nguồn tọa độ |

### Tranh cổ mở đầu các quyển

Lấy từ Wikimedia Commons, giấy phép theo trang nguồn, xem ngày 2026-12-26. Ảnh được cắt mép, thu nhỏ và đổi sang WebP.

| File | Tranh | Giấy phép | Trang nguồn |
|---|---|---|---|
| [tu-vi.webp](destiny-web/public/tranh/tu-vi.webp) | Vùng trời quanh sao Bắc Cực, trích bản đồ sao Đôn Hoàng, Trung Quốc, khoảng thế kỷ 7 đến 8. | Phạm vi công cộng | <https://commons.wikimedia.org/wiki/File:Dunhuang_star_map.jpg> |
| [bat-tu.webp](destiny-web/public/tranh/bat-tu.webp) | Thiên lý giang sơn đồ (trích đoạn đầu), Vương Hy Mạnh, đời Tống, năm 1113. | Phạm vi công cộng | <https://commons.wikimedia.org/wiki/File:Wang_Ximeng_-_A_Thousand_Li_of_River_(Start).jpg> |
| [bat-tu-van.webp](destiny-web/public/tranh/bat-tu-van.webp) | Thu thủy hồi ba, trong tập Thủy đồ của Mã Viễn, đời Tống. | Phạm vi công cộng | <https://commons.wikimedia.org/wiki/File:Ma_Yuan_-_Water_Album_-_The_Waving_Surface_of_the_Autumn_Flood.jpg> |
| [than-so-hoc.webp](destiny-web/public/tranh/than-so-hoc.webp) | Nữ thần Số học đứng giữa Boethius và Pythagoras, tranh khắc trong Margarita philosophica, 1503. | Phạm vi công cộng | <https://commons.wikimedia.org/wiki/File:Houghton_Typ_520.03.736_-_Margarita_philosophica.jpg> |
| [kinh-dich.webp](destiny-web/public/tranh/kinh-dich.webp) | Thiên địa tự nhiên Hà đồ, trong Lục thư bản nghĩa của Triệu Huy Khiêm, đời Minh. | Phạm vi công cộng | <https://commons.wikimedia.org/wiki/File:Bagua_Zhao_Huiqian.jpg> |
| [bat-trach.webp](destiny-web/public/tranh/bat-trach.webp) | La bàn phong thủy, hiện vật Wh.0075 của Bảo tàng Whipple, Cambridge. | CC0 | <https://commons.wikimedia.org/wiki/File:Luopan_-_Whipple_Wh.0075.jpg> |
| [chiem-tinh-2.webp](destiny-web/public/tranh/chiem-tinh-2.webp) | Bầu trời theo Aratus, trong Harmonia Macrocosmica của Andreas Cellarius, 1661. | Phạm vi công cộng | <https://commons.wikimedia.org/wiki/File:Cellarius_Harmonia_Macrocosmica_-_Planisphaerium_Arateum.jpg> |
| [chiem-tinh.webp](destiny-web/public/tranh/chiem-tinh.webp) | Giả thuyết Ptolemy về quỹ đạo hành tinh, cùng tập bản đồ, 1661. | Phạm vi công cộng | <https://commons.wikimedia.org/wiki/File:Cellarius_Harmonia_Macrocosmica_-_Hypothesis_Ptolemaica.jpg> |

## Phần chưa có nguồn đủ dùng

| Phần | Tình trạng |
|---|---|
| Thần số học Chaldea (`NUMEROLOGY_CHALDEAN`) | Không có cách quy đổi chữ cái tiếng Việt |
| Kỳ Môn Độn Giáp (`QIMEN`) | Ngoài phạm vi dự án |
| Mai Hoa Thể/Dụng (`MAIHOA`) | Chưa nghiên cứu phần luận giải |
| Bát Tự: Thông Quan, lưu nguyệt, lưu nhật | Chưa làm |
| Kinh Dịch khi có nhiều hào động | Chưa có quy tắc đáng tin để chọn lời chính |
| Bát Trạch theo từng phòng và vật dụng | Chưa có nguồn được xác minh |
| Vị trí Sao Diêm Vương | VSOP87 không bao gồm, chưa chọn nguồn khác |
