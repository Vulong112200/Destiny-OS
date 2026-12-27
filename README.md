# Destiny OS

**Nền tảng tính toán huyền học tất định và hỗ trợ ra quyết định theo kịch bản.**

Destiny OS **không phải** ứng dụng "AI bói toán". Đây là một rule engine tất định, có kiểm soát phiên bản, trong đó AI chỉ đóng vai trò diễn giải ngôn ngữ ở bước cuối cùng — và hệ thống vẫn hoạt động đầy đủ khi không có AI.

> Nội dung được cung cấp nhằm mục đích tham khảo, nghiên cứu văn hóa/giải trí và hỗ trợ tự phản tư; không phải dự đoán khoa học hay tư vấn y tế, pháp lý, tài chính hoặc đầu tư.

---

## Nguyên tắc cốt lõi

| Nguyên tắc | Ý nghĩa |
|---|---|
| **Tất định trước, AI sau** | Không dùng LLM để tính Bát Tự, Can Chi, Ngũ Hành, Tử Vi, lịch, Tarot hay bất kỳ hard data nào |
| **Mỗi môn theo một trường phái** | Khi các trường phái khác nhau, dự án chọn một, ghi tên trường phái đó cạnh kết quả và theo nhất quán. Không gán nguồn giả |
| **Mâu thuẫn là kết quả hợp lệ** | Các môn nói khác nhau thì bài tổng luận nói rõ chỗ lệch và cách hiểu, không ép về một đáp án |
| **Không có xác suất giả** | Không có điểm số, trọng số hay phần trăm nào trong domain model |
| **Cô lập lỗi** | Một engine hỏng không làm sập các engine độc lập |
| **Tái lập được** | Cùng input + phiên bản + seed ⇒ cùng kết quả |

Trước 2026-12-26 dự án theo luật "không chắc thì không trả lời". Chủ dự án đã bỏ luật đó cho Bát Tự, Tử Vi, Thần số học và Tarot: bốn môn này luôn có lời luận, theo trường phái ghi ở [SOURCES.md](SOURCES.md). Chỗ nào là ước lượng thì kết quả ghi là ước lượng.

### Ba cách xem

| Cách xem | Chạy môn nào |
|---|---|
| **Xem tổng hợp** | Bát Tự, Tử Vi, Thần số học, Tarot; thêm được Kinh Dịch, Bát Trạch, Chiêm tinh |
| **Xem một môn** | Đúng một môn |
| **Tự chọn môn** | Các môn người dùng ghép, ví dụ Bát Tự với Tarot |

Môn người dùng đã chọn thì luôn chạy, kể cả khi chính sách của chủ đề không nêu tên nó; lúc đó nó có trọng lượng thấp hơn trong kết luận chung.

---

## Kiến trúc

Modular monolith trên Java 21 + Spring Boot. Luồng xử lý:

```
Input → Validation → Calendar/Astronomy
      → Deterministic Engines (chạy song song)
      → Evidence → Signal → Applicability
      → Fusion (dựa trên luật, không phải trung bình có trọng số)
      → Scenario → Pruning
      → AI Narrative (tùy chọn) → UI tiếng Việt
```

### Module

| Module | Vai trò |
|---|---|
| `destiny-core` | Kiểu miền cốt lõi. **Không phụ thuộc framework** |
| `destiny-calendar` | Lịch Việt Nam truyền thống + Can Chi (kèm Ngũ Hành / Âm Dương / Tàng Can) — hạ tầng, không phải `MetaphysicalEngine` |
| `destiny-engine-api` | SPI `MetaphysicalEngine<I,O>` |
| `destiny-execution` | Virtual Threads, timeout, cô lập lỗi |
| `destiny-i18n` | Registry nhãn tiếng Việt |
| `destiny-persistence` | JPA + Flyway migrations + methodology registry |
| `destiny-engine-tarot` | Tarot — bộ bài RWS, rút bài có seed, lời luận riêng cho lá xuôi và lá ngược, theo vị trí trong trải bài |
| `destiny-engine-numerology` | Thần số học Pythagoras — 5 chỉ số, Số Trưởng Thành, năm cá nhân, 4 đỉnh cao, số vắng trong tên |
| `destiny-engine-bazi` | Bát Tự — Tứ Trụ, Tàng Can, Thập Thần, vượng nhược, Dụng Thần (Thiệu Vĩ Hoa), Đại Vận, lưu niên, thần sát, và bài luận kèm tín hiệu cho từng lĩnh vực |
| `destiny-engine-fengshui` | Phong Thủy **Bát Trạch** (Phase 10): cung phi + tám hướng Bát Biến Du Niên. Bảng hướng **dẫn xuất từ quy tắc biến hào**, không chép. Phát sinh tín hiệu thật khi có hướng để đối chiếu |
| `destiny-engine-ziwei` | Tử Vi phái Thiên Lương — an sao 12 cung, Tứ Hóa, miếu hãm, Tuần/Triệt, Đại Hạn, Tiểu Hạn, và lời luận từng cung |
| `destiny-fusion` | Tổng hợp kết luận theo luật (không phải trung bình có trọng số) |
| `destiny-scenario` | Điều phối kịch bản — chọn engine áp dụng, không phụ thuộc engine cụ thể |
| `destiny-ai` | Lớp diễn giải AI (Phase 12) — pruning, prompt, provider OpenRouter, fallback phi-AI. Không phụ thuộc engine/fusion/scenario |
| `destiny-api` | REST controllers — không phụ thuộc engine cụ thể nào (qua `EngineTaskFactory`) |
| `destiny-app` | Spring Boot assembly + bộ test kiến trúc |
| `destiny-web` | Frontend Next.js (TypeScript, Tailwind) — dự án npm riêng, **không** thuộc Maven reactor |

Hai ràng buộc kiến trúc được **kiểm tra tự động bằng ArchUnit**, không chỉ ghi trong tài liệu:

- **Fusion không phụ thuộc bất kỳ engine nào** — chỉ phụ thuộc contract `Signal`. Đây là tính chất cho phép xây Fusion trước khi có Bát Tự.
- **Không kiểu miền nào chứa `double`/`float`/`BigDecimal`** làm điểm số hay độ tin cậy. Trung bình có trọng số trở thành *không biểu diễn được*, chứ không chỉ là "không khuyến khích".
- **`destiny-ai` không phụ thuộc engine/fusion/scenario** (ADR D8) — cùng nguyên tắc cô lập với Fusion, để cả hệ thống vẫn dùng được đầy đủ khi module này vắng mặt, bị tắt, hoặc gặp lỗi.

---

## Trạng thái hiện tại

**MVP hoàn chỉnh đầu-cuối — có UI thật, gọi API thật, ra kết quả Fusion thật.** Toàn bộ luồng chạy từ trình duyệt: chọn kịch bản → nhập dữ liệu → gọi API → chạy engine song song → sinh signal thật → tổng hợp theo luật → ghi database → hiển thị kết quả có nhãn tiếng Việt, đúng thứ tự ưu tiên trong `UI_UX_VIETNAMESE_SPEC.md`.

| Phase | Nội dung | Trạng thái |
|---|---|---|
| 0 | Kiểm toán kiến trúc | Xong |
| 1 | Nền tảng: domain, SPI, harness | Xong |
| 2 | Database + methodology registry | Xong |
| 3 | Nền tảng lịch | **Xong** — Can Chi + lịch âm dương đủ dùng; xem ghi chú bên dưới |
| 4 | Thần số học (Pythagoras) | **Xong** — 5 chỉ số + nội dung diễn giải 65 tổ hợp; Chaldean vẫn chặn (không có nguồn) |
| 5 | Tarot | **Xong** — cấu trúc, rút bài, và nội dung diễn giải đủ 78 lá |
| 6 | Fusion | **Xong** — đủ 14/14 test case bắt buộc theo đặc tả, đã có kết quả thật từ engine thật |
| 7 | Scenario | Xong — 9/10 scenario có chính sách thật; chỉ COMPATIBILITY còn đăng ký nhưng chưa có chính sách (vướng kiến trúc dual-chart) |
| — | Lưu trữ Calculation/Evidence/Signal/Fusion (V4-V6) | Xong — `CalculationRecorder`, `result_hash` tái lập được |
| — | **Retention & dọn dẹp (V8)** | **Xong** — phân loại lúc ghi, dry-run, audit trail, batch delete, retry có giới hạn, không bao giờ xóa `USER_SAVED`; tắt mặc định |
| — | REST API (`destiny-api`) | Xong — 3 nhóm endpoint, xác thực bằng test tích hợp HTTP thật với engine thật |
| — | Frontend (`destiny-web`) | **Xong** — Trang chủ, Xem luận giải, Kết quả, Lịch sử (danh sách trên trình duyệt), Hệ thống, Nhật ký |
| 12 | AI Narrative (`destiny-ai`) | **Xong** — pruning, prompt, provider OpenRouter (tùy chọn, tắt mặc định), fallback phi-AI luôn render được; lưu trữ V7 |
| **8a** | **Bát Tự — lập lá số Tứ Trụ** | **Xong** — Tứ Trụ theo Tử Bình (Lập Xuân + Tiết Khí), Tàng Can, Thập Thần, đếm Ngũ Hành; golden test đối chiếu bảng đã công bố |
| **8b-i** | **Bát Tự — Đại Vận (chuỗi vận 10 năm)** | **Xong** — R2 đóng bằng xác minh, không phải chọn trường phái; golden vector cả hai chiều |
| 8b-ii | Bát Tự — luận giải (Dụng Thần, cường độ Nhật Chủ, vận, năm, thần sát) | **Xong** — theo Thiệu Vĩ Hoa, thêm Điều Hầu theo 窮通寶鑑 |
| **10** | **Phong Thủy — Bát Trạch (cung phi & hướng)** | **Xong** — 4/5 mục R7 đã đóng; ranh giới năm được *biểu diễn* (tính cả hai quy ước) chứ không chọn |
| 9 | Tử Vi | **Xong** — phái Thiên Lương |
| 11 | Chiêm tinh | Lập được lá số, hành tinh và góc chiếu; có quyển riêng, không phát tín hiệu |

**Cập nhật bốn môn chính (2026-12-26, quyết định chủ dự án):**

- **Bài luận thật cho từng môn.** Mỗi engine phát một evidence `<ENGINE>_READING` gồm nhiều phần, mỗi phần gắn với một chiều (sự nghiệp, tài chính, quan hệ...). Lời văn nằm trong `src/main/resources/content/*.txt` của từng engine, sửa văn không phải sửa code.
- **Bát Tự** luôn ra Dụng Thần, kể cả khi thiếu giờ sinh (luận trên ba trụ). Trước đây 34,4% lá số bị từ chối. So với 10 lá mẫu trong sách, khớp 6 (trước đây 4).
- **Tử Vi** là engine mới. Vị trí sao trùng `lasotuvi` trên 500 lá số ngẫu nhiên.
- **Thần số học** sửa chữ Y: "Lý Vỹ" trước đây ra Số Linh Hồn bằng 0.
- **Tổng luận** viết thành bài hoàn chỉnh cả khi AI tắt.
- **Sửa lỗi múi giờ:** người sinh ở miền Bắc các năm 1955-1959 và 1968-1975 trước đây bị lệch một giờ ở Bát Tự và Bát Trạch.

Các mục cập nhật bên dưới là ghi chép theo thời điểm; chỗ nào nói Bát Tự không phát tín hiệu hoặc Dụng Thần bị chặn thì mục này thay thế.

**Cập nhật Scenario + R5 (2026-08-23, quyết định chủ dự án):**

- **9/10 scenario giờ có chính sách áp dụng thật.** Bảy scenario mới (CAREER,
  FINANCE, RELATIONSHIP, PURCHASE, TRAVEL, PROJECT, GENERAL_DECISION) được
  xây từ bằng chứng thực hành truyền thống có tên riêng cho từng engine
  (`docs/research_drafts/scenario_scope_reference.md`), không phải suy diễn
  từ dimension engine tự khai (cách đó đã thất bại chính bài test của nó, xem
  `DECISION_LOG.md`). Engine vắng mặt trong một scenario nghĩa là **không tìm
  được nhánh truyền thống nào**, không phải bị quên. **COMPATIBILITY** cố ý
  vẫn để trống: bằng chứng mạnh nhất của nó (Bát Tự hợp hôn, Tử Vi xem tuổi,
  Chiêm tinh synastry) đều cần **hai lá số**, mà kiến trúc hiện tại chỉ nhận
  một.
- **R5 (ephemeris) chốt: tự xây trên nền Meeus/VSOP87**, không dùng Swiss
  Ephemeris. `SolarPosition.java` đã là một cài đặt Meeus có trích dẫn, đối
  chiếu chéo, golden-test; cùng cuốn sách có cả hành tinh lẫn Mặt Trăng, và
  độ chính xác không phải tiêu chí phân biệt (giới hạn hiện có dư ~100 lần so
  với orb hẹp nhất của chiêm tinh). R6 (Tropical + Whole Sign) cũng đã chốt —
  chi tiết ở `docs/DECISION_LOG.md`.

**Cập nhật Đại Vận (2026-08-22):** R2 là mục nghiên cứu **đầu tiên đóng lại bằng
xác minh thuần túy** — không có trường phái nào được chọn, vì không nguồn nào bất
đồng về quy tắc chiều hay tỉ lệ quy đổi. Ba điều đáng nói:

1. **Câu hỏi "đếm tới mốc nào" không cần nguồn để trả lời.** Mười hai mốc mà
   `SolarYear` đang dùng làm ranh giới tháng *chính là* 12 Tiết — nên mọi đáp án
   khác sẽ mâu thuẫn với Trụ Tháng đang được golden-test. Nguồn chỉ là xác nhận.
2. **"Mâu thuẫn làm tròn" đã không đứng vững.** Sáu ví dụ có đáp án đã công bố
   đều dùng phép quy đổi chính xác; **không ví dụ nào** dùng một quy tắc làm
   tròn. Các mô tả làm tròn chỉ có trong văn xuôi, nên được coi là *cách nói
   tuổi thành số nguyên* và cố ý không cài vào engine.
3. **Đại Vận là lá số, không phải lời luận.** Engine vẫn **không phát sinh tín
   hiệu nào** — một vận chỉ tốt hay xấu khi đã có Dụng Thần (R1) và cường độ
   Nhật Chủ (R3). `LuckPillar` không có trường nào chứa được phán định, và có
   test khóa danh sách trường lại.

Golden vector đầu-cuối cả hai chiều, từ nguồn ngoài dự án: 1990-01-01 (nghịch,
25 ngày → 8 tuổi 4 tháng) và âm 17/1/1994 (thuận, 8 ngày → 2 năm 8 tháng). Một ví
dụ **không** tái lập được đã được ghi lại thay vì lặng lẽ bỏ.

Giới tính là **tùy chọn** ở Bát Tự (khác Phong Thủy, nơi nó bắt buộc): thiếu nó
thì mất Đại Vận và lá số vẫn nguyên vẹn — và không bao giờ có giá trị mặc định,
vì một chiều đoán sẽ chạy ngược toàn bộ chuỗi mà trông vẫn đúng.

**Quy trình hai model:** phần thu thập do một model nhỏ chạy, phần xác minh do
model lớn, dừng lại giữa hai bước theo yêu cầu của chủ dự án. Vòng xác minh **bắt
được ba lỗi** trong tài liệu thu thập — trong đó một kết luận *ngược hẳn* về một ô
của bảng Tứ Hóa — đúng loại lỗi sống sót qua tiêu chí "nhiều nguồn cùng nói".
Chi tiết ở `docs/research_drafts/VERIFICATION_OPUS.md`.

**Cập nhật Retention (2026-08-22):** Trước đây **mọi calculation được lưu vĩnh
viễn**, kể cả một lượt xem "hôm nay nên làm gì" dùng một lần — trái trực tiếp
CLAUDE.md §7. Khoảng trống này vô hình vì không có gì hỏng, database chỉ phình
lên. Nay mỗi lần tính được phân loại (`EPHEMERAL` / `USER_SAVED` /
`PERSISTENT` / `AUDIT`) và gắn hạn **ngay lúc ghi**, có job dọn dẹp đúng theo
`DATA_MODEL_AND_RETENTION.md` §11: dry-run, audit trail, batch delete, retry có
giới hạn, và **không bao giờ xóa `USER_SAVED`**.

Ba điểm thiết kế đáng nói:

1. **Job tắt mặc định, và khi tắt thì bean không tồn tại.** Một `if` bên trong
   method sẽ để lại một scheduled task đang sống, chỉ cách một lần refactor là
   bắt đầu xóa thật.
2. **Phân loại lúc ghi, không phải lúc dọn.** Suy lại policy lúc dọn dẹp sẽ
   khiến việc rút ngắn thời hạn lưu trở thành *hồi tố* — một lần sửa config âm
   thầm biến thành một lần xóa.
3. **Người dùng có đường thoát, và được cho biết trước.** Trang kết quả nêu
   ngày sẽ xóa kèm nút "Lưu kết quả" (`POST /api/v1/calculations/{id}/save`).
   Nếu không có cách chạm tới `USER_SAVED`, quy tắc "không xóa USER_SAVED" chỉ
   là một nhánh chưa từng được kiểm.

**Cập nhật Observability (2026-08-22):** CLAUDE.md §5 yêu cầu mỗi engine có
timeout, cancellation, error isolation **và metrics**. Ba cái đầu đã là cấu trúc
từ Phase 1; cái thứ tư không tồn tại — một engine timeout trên production chỉ để
lại một dòng log. Nay mỗi lần chạy engine đều được đo (status thật chứ không phải
cờ thành/bại, cờ `timedOut` riêng, và **thời gian chờ permit** — thứ phân biệt
"engine chậm" với "hệ thống bão hòa"), qua một interface trong
`destiny-execution` và một implementation Micrometer trong `destiny-app`.

Hai điểm đáng nói:

1. **Metrics không bao giờ được làm hỏng phép tính.** Một metrics backend cấu hình
   sai không được phép biến một phép tính đúng thành lỗi — có test dùng backend
   *cố tình throw* để xác nhận.
2. **Danh sách endpoint Actuator được ghim cứng, không để mặc định.** `/actuator/env`
   và `/configprops` sẽ render `OPENROUTER_API_KEY` cùng mật khẩu database cho bất
   kỳ ai chạm được tới cổng. Mặc định của Boot hôm nay là bảo thủ, nhưng "hôm nay"
   không phải bảo đảm xuyên phiên bản, và giá của một hồi quy ở đây là một
   credential bị lộ. `ActuatorExposureTest` assert những endpoint đó trả 404.

**Một giả thuyết bị loại, có chủ đích:** 8 scenario còn thiếu chính sách áp dụng
*có thể* dẫn xuất từ dimension mà engine tự khai báo — nhưng giả thuyết đó **thất
bại** chính bài kiểm của nó (`DAILY_ACTION` cần `{DAILY, TIMING}`, mà
`FENGSHUI_KUA` không khai báo dimension nào trong đó, dù Master Spec §7 xếp nó
`MEDIUM`). Nới quy tắc cho vừa hai ví dụ thì nó không còn là dẫn xuất — nên loại,
và ghi lại. Thứ đóng được việc này là một quyết định sản phẩm của chủ dự án, không
phải một vòng nghiên cứu.

**Cập nhật Phong Thủy Bát Trạch (2026-08-22):** Vòng nghiên cứu R7 thứ nhất đã
**dừng lại có chủ đích** vì bảng 8×8 hướng chỉ tìm được ở một nguồn, mà bảng đó
sai cấu trúc ở 4 ô. Vòng thứ hai tìm được **quy tắc sinh ra bảng đó** — và điều
này đổi hẳn bản chất vấn đề: từ "64 ô phải tin" thành "8 trường hợp phải dẫn
nguồn", cộng một bảng dẫn xuất *kiểm chứng được* với dữ liệu đã công bố.

Quy tắc được coi là giả thuyết và mang đi kiểm: khớp **60/64** ô bảng tiếng Anh,
khớp **8/8** trang cung Cấn của một nguồn Việt (kể cả hai ô tranh chấp, ở đó
nguồn Việt bác bảng tiếng Anh). Bốn ô lệch được xác định là lỗi của một nguồn bằng
ba luận cứ độc lập: nguồn Việt bác trực tiếp, tính đối xứng mà quy tắc dựa trên
hiệu hào bảo đảm theo cấu trúc, và tỉ lệ 6:2 ngay trong chính bảng đó.

**Ranh giới năm vẫn mở, và được *biểu diễn* chứ không chọn.** Thực hành Việt dùng
năm âm lịch, cổ điển dùng Lập Xuân, không nguồn nào phân định — và **kết luận R18
của Bát Tự không chuyển sang được**, vì bằng chứng của R18 nói về bảng Tứ Trụ, chứ
không nói về thực hành cung phi. Engine tính **cả hai**: trùng nhau (đại đa số) thì
cho đáp án dứt khoát; khác nhau thì nêu cả hai, không công bố bảng tám hướng, và
không phát tín hiệu. R7 vì thế là `PARTIALLY_RESOLVED` — làm tròn lên `RESOLVED`
sẽ làm một câu hỏi còn mở trở nên vô hình.

Đây cũng là **tín hiệu Phong Thủy đầu tiên tới Fusion** — nhưng chỉ khi người dùng
nhập hướng nhà/phòng: Bát Trạch xét quan hệ giữa người và một hướng, nên cung phi
đứng một mình là thông tin, không phải phán định.

**Cập nhật Bát Tự (2026-08-22):** Phase 8 được **tách làm hai** — 8a lập lá số,
8b luận giải (`docs/DECISION_LOG.md`). Cả ba mục chặn Phase 8 (R1 Dụng Thần,
R2 Đại Vận, R3 cường độ Nhật Chủ) đều thuộc phần *luận giải*; không mục nào
liên quan đến việc lập lá số, mà việc lập lá số đã được cụm Calendar mở khóa
từ 2026-08-19. Module mới `destiny-engine-bazi` tính Tứ Trụ theo quy ước
**Tử Bình** (Trụ Năm đổi tại Lập Xuân, Trụ Tháng theo Tiết Khí — không phải
Tết và không phải tháng âm lịch), Ngũ Hành + Âm Dương của mọi can chi, Tàng
Can, Thập Thần so với Nhật Chủ, và số đếm Ngũ Hành.

Ba điều làm cho việc tách này trung thực chứ không chỉ tiện:

1. **Engine không phát sinh tín hiệu nào.** Một `Signal` bắt buộc có
   `Polarity`, và polarity Bát Tự bắt buộc cần R1 + R3 —
   `BaziEngineTest.emitsNoSignals` làm hỏng build nếu danh sách đó khác rỗng.
   Bát Tự vì thế **không góp phiếu** vào Fusion; nó góp *lá số*.
2. **Status là `PARTIAL`, không phải `SUCCESS`**, kèm `ResearchReference`.
3. **Ba phần bị chặn là nội dung trả về, không phải chỗ trống.** Mỗi phần mang
   tên tiếng Việt, mã nghiên cứu, lý do và các trường phái đang khác nhau, và
   mỗi phần cũng là một cảnh báo *critical* nên pruning của lớp AI không cắt
   được. Giao diện hiển thị "Dụng Thần — cần xác minh thuật toán (R1)", không
   bao giờ là một lá số âm thầm thiếu Dụng Thần.

Hai mục nghiên cứu mới phát sinh khi làm phần này: **R18** (ranh giới năm Lập
Xuân hay Tết — chọn Lập Xuân, khai báo thẳng, và mọi ca sinh giữa Tết và Lập
Xuân đều được báo cả hai đáp án chứ không tự chọn giúp) và **R19** (thời điểm
Tiết Khí lệch tới ~16 phút so với bảng công bố vì chuỗi Meeus low-precision bỏ
nutation và aberration — xử lý bằng cửa sổ cảnh báo 40 phút, và độ lệch đó
được assert trực tiếp trong test nên không thể âm thầm thu nhỏ).

Endpoint mới `GET /api/v1/labels` trả toàn bộ nhãn tiếng Việt theo tên enum —
cần thiết vì lá số đi tới giao diện qua `Evidence.fact` với tên kỹ thuật thô,
và hai phương án còn lại (nhúng tiếng Việt vào output engine, hoặc nhân đôi
bảng nhãn sang TypeScript) đều tệ hơn.

**Cập nhật AI Narrative (2026-08-20):** Module `destiny-ai` hiện thực hóa Phase 12 theo đúng `AI_NARRATIVE_SPEC.md` và ADR D8. Luồng: prune evidence theo đúng thứ tự ưu tiên đặc tả (CRITICAL → CONFLICT → STRONG → MEDIUM liên quan kịch bản → cảnh báo → giới hạn, ngân sách 8–20 signal) → dựng prompt hệ thống đúng nguyên văn đặc tả → gọi OpenRouter (nếu bật và có API key/model) qua `RestClient`, timeout + tối đa 1 lần thử lại cho lỗi tạm thời → validate schema JSON phản hồi → nếu bất kỳ bước nào thất bại (tắt, thiếu key, timeout, 429, 5xx, JSON hỏng, phản hồi rỗng), hệ thống **luôn** trả về báo cáo phi-AI dựng từ đúng dữ liệu tính toán thật, không bao giờ throw lỗi hay chặn request. Endpoint mới: `POST`/`GET /api/v1/calculations/{id}/narrative`. Không model OpenRouter mặc định nào được hardcode — danh mục model miễn phí thay đổi theo thời gian, người vận hành phải tự xác nhận và cấu hình qua `DESTINY_AI_OPENROUTER_MODEL`. 38 test riêng cho `destiny-ai` (310 tổng, tăng từ 257) cộng 1 luật ArchUnit mới xác nhận `destiny-ai` cô lập khỏi engine/fusion/scenario giống hệt Fusion (ADR D5).

**Cập nhật nội dung diễn giải (2026-08-19):** Tarot (R11) và Numerology đã có đủ nội dung tiếng Việt (78 lá × 7 trường; 65 tổ hợp số), bám theo truyền thống Rider-Waite-Smith và Pythagorean hội tụ rộng rãi, viết một lần thành dữ liệu Java tĩnh — không sinh lúc runtime (CLAUDE.md Rule B). Hai engine giờ phát sinh signal thật, và Fusion lần đầu tiên cho ra kết quả thật (không còn `INSUFFICIENT_EVIDENCE`) — ví dụ một lượt Tarot với 3 lá mang polarity trái chiều cho ra `MAJOR_CONFLICT`, đúng tinh thần Rule E.

**Cập nhật Calendar Engine (2026-08-19):** R10 (ranh giới giờ Tý 23:00 + chính sách giờ mặt trời) đã được chủ dự án chốt. R9, R14a, R15, R16 (tiết khí, múi giờ lịch sử, điểm sóc, tháng nhuận) đã **`RESOLVED`** — cài đặt độc lập bằng Java, trích dẫn Jean Meeus *Astronomical Algorithms* (1998), đối chiếu byte-chính-xác với 2 bản port cộng đồng lâu năm và golden-test trực tiếp với bảng ví dụ gốc của Hồ Ngọc Đức. Riêng **ranh giới địa lý Bắc/Nam** giai đoạn 1955–1975 (R14b) vẫn `RESEARCH_REQUIRED` — không có nguồn nào cho phần này; một lần tính rơi vào vùng chưa xác định sẽ trả về "chưa xác định được", không suy đoán. Chi tiết ở `docs/RESEARCH_BLOCKERS.md` và `docs/DECISION_LOG.md` (không push lên git).

**18** methodology đã được đăng ký vào registry với trạng thái thật: **9** `PRODUCTION_READY` (Tarot, Thần số học Pythagoras, Lịch Việt Nam truyền thống, ba mục Bát Tự, Tử Vi, Phong Thủy Bát Trạch, và Kinh Dịch — hào làm chủ), nhiều mục `CONTENT_REQUIRED` tính được (các lớp quẻ từ/hào từ của Kinh Dịch; góc chiếu lá số chiêm tinh), còn lại `RESEARCH_REQUIRED`/`DECISION_REQUIRED`/`OUT_OF_SCOPE`.

Các engine chưa triển khai **vẫn được đăng ký và hiển thị**, kèm lý do — thay vì bị ẩn đi. Người dùng nhìn thấy `Chưa triển khai` hoặc `Cần xác minh thuật toán`, không phải một câu trả lời tự tin nhưng sai.

---

## Build

Yêu cầu JDK 21 trở lên và Maven 3.9+.

```bash
mvn verify
```

### Chạy thật với database (Neon Postgres)

`mvn verify` chỉ dùng H2 trong bộ nhớ (profile `test`) — không cần cấu hình gì
thêm. Nhưng để **chạy** ứng dụng thật (`mvn -pl destiny-app spring-boot:run`
hoặc `java -jar`), cần một Postgres thật vì profile mặc định
(`application.yml`) chưa cấu hình sẵn datasource nào — tránh hardcode
credentials vào file commit (Master Spec §28).

1. Sao chép `.env.example` thành `.env` ở gốc repo, điền thông tin kết nối
   direct của Neon (Neon Console → project → Connect):
   `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
   `SPRING_DATASOURCE_PASSWORD`. Dùng **direct host**, không dùng host có
   hậu tố `-pooler`; giữ `sslmode=require` trong URL. `neon init` cũng kéo
   `DATABASE_URL` và `DATABASE_URL_UNPOOLED` vào `.env.local`, nhưng Spring
   đọc ba biến `SPRING_DATASOURCE_*` trong `.env`.
2. Đặt `DESTINY_DB_POOL_MIN_IDLE=0` để Hikari không giữ kết nối idle và
   đánh thức compute Neon khi ứng dụng không có việc. `.env` và `.env.local`
   đều bị `.gitignore` loại trừ, không bao giờ được commit.
   Trên Render, đặt thêm `MANAGEMENT_HEALTH_DB_ENABLED=false`: health check
   `/actuator/health` mặc định truy vấn database mỗi lần gọi, khiến Neon không
   ngủ được. Đổi lại, health check sẽ không còn báo khi database gặp sự cố.
3. Chạy `java -jar destiny-app/target/destiny-app-*.jar` **từ thư mục gốc
   repo** (nơi `.env` nằm) — `spring-dotenv` tự nạp file này vào Spring
   Environment lúc khởi động, Flyway tự chạy migration lên Postgres thật.

**Lưu ý (phát hiện khi verify frontend):** `application-test.yml` chỉ nằm ở
`src/test/resources` nên **không** được đóng gói vào jar chạy thật —
`-Dspring.profiles.active=test` trên jar đã build vô nghĩa (không có H2
trong classpath runtime). Chạy jar đã build luôn nghĩa là chạy với Postgres
thật; H2 chỉ tồn tại trong vòng đời `mvn test`. Ngoài ra, nếu chạy jar từ
thư mục gốc repo (để `.env` được nạp), biến `SPRING_DATASOURCE_URL` từ
`.env` có độ ưu tiên **cao hơn** `application-test.yml` dù profile nào đang
bật — một lý do nữa để không cố ép H2 vào jar đã đóng gói.

### Chạy frontend (`destiny-web`)

```bash
cd destiny-web
npm install
cp .env.local.example .env.local   # NEXT_PUBLIC_API_BASE_URL=http://localhost:8080
npm run dev
```

Cần `destiny-app` đang chạy (xem trên) — frontend gọi thẳng 3 nhóm endpoint
của `destiny-api` qua CORS (`WebCorsConfig`, chỉ mở cho
`http://localhost:3000`). Mở `http://localhost:3000`.

`/bai-mau` không cần backend: trang này vẽ từ file `src/data/bai-mau.json`.
Sau khi sửa lời luận, xuất lại file đó từ thư mục gốc (chạy trên H2):

```bash
mvn -pl destiny-app -am test -Dtest=ScenarioApiIntegrationTest \
  -Dsurefire.failIfNoSpecifiedTests=false \
  -Dbai-mau="$PWD/destiny-web/src/data/bai-mau.json"
```

Kiểm tra web: `npm test`, `npm run typecheck`, `npm run lint`, `npm run build`.

### Triển khai (backend Render, frontend host riêng)

`Dockerfile` chỉ build **backend** (`destiny-app`); `.dockerignore` loại
`destiny-web` vì frontend là deployable riêng. Nghĩa là hai bên nằm ở hai
origin khác nhau, và **phải khai báo cho nhau biết** — thiếu một trong hai biến
dưới đây thì trình duyệt báo đúng một câu vô nghĩa: *"Không thể kết nối tới hệ
thống tính toán."*

**1. Trên host của frontend — `NEXT_PUBLIC_API_BASE_URL`**

```bash
NEXT_PUBLIC_API_BASE_URL=https://<ten-service>.onrender.com
```

Ba cái bẫy, theo thứ tự hay dính:

- `destiny-web/.env.local` **bị gitignore** (`destiny-web/.gitignore` dòng
  `.env*`), nên giá trị local **không** đi theo repo. Không đặt biến này trên
  host thì `lib/api.ts` rơi về mặc định `http://localhost:8080` — tức trình
  duyệt của *người dùng cuối* tự gọi vào máy của chính họ.
- Next.js **nhúng `NEXT_PUBLIC_*` lúc build**, không phải lúc chạy. Phải đặt nó
  là biến môi trường **build-time**; đặt runtime rồi restart sẽ không có tác
  dụng, phải build lại.
- Phải là **`https://`**. Trang HTTPS gọi `http://` bị trình duyệt chặn vì
  mixed content, và lỗi hiện ra y hệt lỗi mạng.

**2. Trên Render (backend) — `APP_CORS_ALLOWED_ORIGINS`**

```bash
APP_CORS_ALLOWED_ORIGINS=https://<domain-frontend>
```

Mặc định chỉ là `http://localhost:3000` (xem `WebCorsConfig`). Không thêm origin
thật của frontend thì **mọi** request bị trả `403 Invalid CORS request` ngay ở
bước preflight. Nhiều origin thì ngăn cách bằng dấu phẩy, không có khoảng trắng:

```bash
APP_CORS_ALLOWED_ORIGINS=https://a.vercel.app,https://destiny-os.com
```

**Cách kiểm tra nhanh, không cần mở trình duyệt** — chạy preflight thủ công:

```bash
curl -i -X OPTIONS https://<backend>/api/v1/scenarios/career \
  -H "Origin: https://<frontend>" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: content-type"
```

`200` kèm header `Access-Control-Allow-Origin` là đúng. `403 Invalid CORS
request` nghĩa là thiếu origin trong `APP_CORS_ALLOWED_ORIGINS`.

**Lưu ý gói free của Render:** service ngủ sau một khoảng không có request, nên
lần gọi đầu tiên mất ~50s để khởi động lại. Đó là chậm, không phải lỗi — nhưng
với người dùng thì khó phân biệt.

Nếu đợi rồi mà web vẫn báo chưa kết nối được máy chủ tính toán, xem Render trả gì:

```bash
curl -i https://<backend>/actuator/health
```

`429` kèm `x-render-routing: hibernate-rate-limited` nghĩa là request bị chặn ở
Render, chưa tới ứng dụng. Phản hồi này không có header CORS nên trình duyệt chỉ
thấy `TypeError`. Xem **Events** và **Logs** của service trên Render rồi restart;
đừng gọi lại dồn dập.

### Bật AI Narrative (tùy chọn, tắt mặc định)

Hệ thống chạy đầy đủ mà **không cần** phần này — mọi kịch bản vẫn ra kết quả
Fusion thật và một báo cáo phi-AI dựng từ đúng dữ liệu tính toán
(`ADR D8`). Muốn bật diễn giải AI thật qua OpenRouter, thêm vào `.env`:

```bash
DESTINY_AI_ENABLED=true
OPENROUTER_API_KEY=<api-key-cua-ban>
DESTINY_AI_OPENROUTER_MODEL=<model-mien-phi-ban-da-xac-nhan-con-ton-tai>
```

Không có model mặc định nào được hardcode — danh mục model miễn phí của
OpenRouter thay đổi theo thời gian, phải tự xác nhận model còn khả dụng.
Gọi `POST /api/v1/calculations/{id}/narrative` sau khi đã có `calculationId`
từ một lần chạy kịch bản.

#### Bật AI trên môi trường deploy — bốn cái bẫy, cả bốn đều im lặng

Tầng AI được thiết kế để **suy giảm im lặng** (`ADR D8`): thiếu cấu hình thì nó
trả `200` kèm báo cáo phi-AI, không lỗi, không cảnh báo. Đó là hành vi đúng cho
người dùng cuối, nhưng nó cũng khiến bốn nguyên nhân dưới đây **hiện ra y như
nhau** khi bạn nhìn từ trình duyệt.

**1. Container không tự có biến AI nào.** `Dockerfile` không set `ENV` nào, và
`.dockerignore` loại `.env`. Nên trên Docker/Render, giá trị mặc định áp dụng:
`destiny.ai.enabled=false`, key rỗng, model rỗng → `FallbackReason.AI_DISABLED`.
Phải đặt **trong env panel của host**, không phải trong `.env`:

```bash
DESTINY_AI_ENABLED=true
OPENROUTER_API_KEY=<api-key>
DESTINY_AI_OPENROUTER_MODEL=<model-da-xac-nhan-con-ton-tai>
DESTINY_AI_OPENROUTER_FALLBACK_MODELS=<model-2>,<model-3>,openrouter/free
APP_CORS_ALLOWED_ORIGINS=https://<domain-that-cua-web>
```

Cả **ba** biến đầu phải khác rỗng, nếu không bean provider không được tạo và
kết quả là `NO_API_KEY` — vẫn `200`, vẫn có báo cáo, chỉ là không có AI.

**2. Chạy jar sai thư mục (áp cho cả môi trường local).** `spring-dotenv` đọc
`.env` theo **thư mục làm việc của process**. Phải chạy từ **gốc repo**:

```bash
java -jar destiny-app/target/destiny-app-*.jar    # từ gốc repo, không phải từ destiny-app/
```

**3. `NEXT_PUBLIC_API_BASE_URL` được nhúng lúc BUILD, không phải lúc chạy.**
Next inline biến `NEXT_PUBLIC_*` vào bundle, nên đặt biến rồi restart **không
có tác dụng gì** — phải build lại. Ba cái bẫy con: `.env.local` bị gitignore nên
giá trị local không bao giờ theo lên host; thiếu biến thì code lặng lẽ dùng
`http://localhost:8080`; và phải là `https://` nếu web chạy https, không thì
trình duyệt chặn mixed content.

**4. Một bản diễn giải fallback đã lưu sẽ không tự tạo lại.**
`NarrativeRecorder` là **upsert và ghi cả kết quả fallback**. Nên một
calculation từng sinh narrative lúc AI đang tắt sẽ được phục vụ bản fallback đó
mãi. Từ 2026-09-01 web tự `POST` lại khi thấy nguồn là fallback, và panel có nút
**"Tạo lại phần diễn giải"** — nhưng khi thử nghiệm, **hãy dùng một calculation
mới**, đừng dùng id cũ.

#### Chẩn đoán trong một lệnh

Panel giờ hiện **lý do bằng tiếng Việt** ngay trên trang khi nguồn là fallback
("Phần diễn giải AI đang tắt" / "Chưa cấu hình dịch vụ AI" / …), nên thường
không cần mở log nữa. Muốn kiểm từ dòng lệnh:

```bash
curl -s -X POST $BACKEND/api/v1/calculations/<id-moi>/narrative | python -m json.tool
```

| `source` / `fallbackReason` | Nguyên nhân |
|---|---|
| `AI_GENERATED` | backend tốt — lỗi nằm ở phía web (bẫy 3 hoặc 4) |
| `AI_DISABLED` | `.env` không được đọc, hoặc thiếu `DESTINY_AI_ENABLED` (bẫy 1, 2) |
| `NO_API_KEY` | thiếu API key **hoặc** thiếu model (bean provider không được tạo) |
| `RATE_LIMITED` / `PROVIDER_UNAVAILABLE` / `MALFORMED_JSON` | lỗi phía provider — log `WARN` của `OpenRouterNarrativeProvider` nêu rõ model nào và lý do đã map |

Trường `model` trong response cho biết **model nào thực sự trả lời**. Nếu nó
không phải model chính bạn đặt, chuỗi fallback đã rơi qua — các model đứng
trước đã thất bại, và đó là tín hiệu nên xác minh lại danh mục model miễn phí.

**Ngân sách thời gian.** Chuỗi model bị chặn bởi một **deadline tổng**
(`DESTINY_AI_OPENROUTER_TOTAL_DEADLINE_MS`, mặc định 45s) chứ không phải
timeout từng lượt gọi — trước đây trường hợp tệ nhất là
`2 lần thử × 4 model × 25s = 200s`, đủ để nền tảng serverless kill hàm render
trước khi backend kịp trả lời. Phía web, lệnh gọi narrative có `AbortSignal`
riêng và trang kết quả export `maxDuration`.


Bộ test hiện tại — 793 test, đều qua (một test xuất bài mẫu chỉ chạy khi có `-Dbai-mau`):

- **bất biến miền** — trạng thái trung thực, tách `NOT_APPLICABLE` khỏi `NEUTRAL`, bảo toàn tính bất định
- **harness thực thi** — timeout, cô lập ngoại lệ, giới hạn đồng thời, thất bại một phần
- **metrics & vận hành** — mọi nhánh kết thúc của engine đều được đo (kể cả timeout, exception, và câu trả lời-không trung thực, mỗi loại giữ status riêng); một metrics backend cố tình throw **không** làm hỏng được phép tính; và một test về những gì *vắng mặt*: `/actuator/env`, `/configprops`, `/heapdump`… đều phải 404, vì hai endpoint đầu sẽ render `OPENROUTER_API_KEY` và mật khẩu database
- **kiến trúc** — ranh giới module, cấm phụ thuộc chéo, cấm số thực trong domain **và trong mọi engine** (một ngoại lệ duy nhất được nêu tên: kinh độ nơi sinh — toạ độ địa lý, không phải điểm số)
- **phủ nhãn tiếng Việt** — mọi enum hướng tới người dùng đều có nhãn, không nhãn nào ngụ ý xác suất
- **Calendar** — bảng ví dụ tính mẫu gốc của Hồ Ngọc Đức (1983-1986), 4 năm lệch Việt/Trung có tên cụ thể (1985, 2007, 2030, 2053), quét Tết toàn bộ 1900-2100, chu kỳ Can Chi 60 năm, ranh giới giờ Tý 23:00, không suy đoán khi vùng miền chưa xác định (R14b)
- **Tarot** — đúng cấu trúc 78 lá RWS, rút bài xác định theo seed, không thiên vị khi xoay lá, không trùng lá trong một lần rút, cả 78 lá đều có nội dung diễn giải thật và sinh đúng tối đa 5 signal/lá
- **Thần số học** — golden test đối chiếu ví dụ tính mẫu từ nguồn độc lập (không tự sinh từ code), chuẩn hóa tên tiếng Việt đúng (kể cả trường hợp `đ` không phân rã Unicode), giữ số chủ đạo 11/22/33, cả 65 tổ hợp (loại số × giá trị) đều có nội dung diễn giải và sinh signal thật; chữ Y là nguyên âm khi không đứng cạnh nguyên âm khác
- **Kinh Dịch** — 4 phương pháp gieo quẻ với phân phối xác suất tự suy ra bằng tổ hợp học (Tam Tiền 1:3:3:1, Thi Thảo 4:20:28:12); đủ 64 quẻ từ + 386 hào từ, và **mọi khẳng định về nội dung đều kiểm một tính chất suy dẫn được ĐỘC LẬP với chính dữ liệu đang kiểm** — nhãn hào phải khớp âm/dương thật của quẻ (phép này bắt được 2 lỗi thật của sách nguồn), chữ Hán phải là CJK Unified chứ không phải Kangxi Radical, quẻ từ phải mở đầu bằng tên quẻ của chính nó, lời dịch không được chứa marker lời bình, và bảng phải có đúng 386 entry; cực tính cát/hung được **đối chiếu chéo với chính bản dịch Ngô Tất Tố** (吉→"tốt" 113/119, 咎→"lỗi" 88/91) nên đảo một cực tính sẽ làm build đỏ; golden test hào làm chủ đối chiếu hai ví dụ in trong nguồn (quẻ 16→hào 4, quẻ 43→hào 6)
- **Fusion** — đủ 14/14 test case bắt buộc của đặc tả: đếm nguồn theo engine riêng biệt (không theo signal), tín hiệu critical sống sót qua đa số, methodology conflict không bị tự động gộp
- **Scenario** — chỉ chạy engine được chính sách nêu tên, applicability chỉ thu hẹp không mở rộng, scenario chưa có chính sách thì không chạy gì cả thay vì đoán
- **Lưu trữ tính toán** — round-trip đầy đủ Calculation/Evidence/Signal/Fusion/Conflict, `result_hash` giống hệt nhau khi cùng input/version/seed/outcome và khác nhau khi bất kỳ yếu tố nào đổi
- **persistence & registry** — round-trip identity, guard "status cho phép tính toán thì bắt buộc có school/source", độ chính xác của 11 methodology đã seed đối chiếu `RESEARCH_BLOCKERS.md`, và một smoke test khởi động toàn bộ Spring context thật
- **REST API** — unit test cho từng service (dùng `StubEngine` cục bộ, không phụ thuộc engine thật), slice `@WebMvcTest` cho từng controller (status code, `ApiExceptionHandler`, methodology bị chặn nghiên cứu trả 200 chứ không phải 404), và một test tích hợp HTTP đầu-cuối chạy `TarotEngine`+`NumerologyEngine` thật qua cổng ngẫu nhiên, có ghi vào database rồi đọc lại đúng `resultHash`
- **Bát Trạch** — 4 hàng golden từ nguồn đã công bố và 6 bất biến cấu trúc (đối xứng, hình vuông Latin Đông×Tây, Phục Vị chỉ ở chính hướng…); quét 1900–2100 × 2 giới tính xác nhận không bao giờ lọt ra cung 5; ba mức hung không bị làm phẳng (Hoạ Hại ra `CAUTION`, Tuyệt Mệnh ra `NEGATIVE`); thiếu giới tính là lỗi đầu vào chứ không phải giá trị mặc định; mâu thuẫn ranh giới năm nêu cả hai cung phi và không phát tín hiệu
- **Retention** — kết quả đã lưu sống sót dù đã quá hạn (assertion quan trọng nhất: đây là ca mà job sẽ hủy thứ người dùng chủ động yêu cầu giữ), dry-run không xóa gì nhưng vẫn ghi audit, xóa đúng thứ tự khóa ngoại trên fixture *đầy đủ* (evidence + signal trích evidence + fusion + conflict), chạy hai lần thì lần sau không còn gì, thời hạn ≤ 0 bị từ chối lúc khởi động, và `EPHEMERAL` không có expiry là **không biểu diễn được**
- **Bát Tự** — golden test đối chiếu bảng Tứ Trụ đã công bố cho 6 mốc, trong đó cặp 4/5-02-1984 nằm hai bên Lập Xuân (23:18:44 giờ Bắc Kinh) trong khi Tết 1984 đã qua từ 2/2 — đúng cặp phân biệt quy ước Lập Xuân với quy ước Tết; quy tắc Thập Thần kiểm cả 100 cặp can và xác nhận mỗi Nhật Chủ ánh xạ song ánh lên 10 vai; lá số ngẫu nhiên nào cũng ra Dụng Thần, kể cả khi thiếu giờ sinh; sinh 1955-1975 mà không rõ miền thì dùng UTC+7 kèm cảnh báo; mâu thuẫn R18 nêu cả hai đáp án; cờ ranh giới Tiết Khí có và không báo động giả
- **Tử Vi** — các lá số cố định đối chiếu với `lasotuvi`, và 2.000 lá số ngẫu nhiên xác nhận mọi cung đều có lời luận
- **Can Chi mở rộng** — bảng Ngũ Hành/Âm Dương, Thổ xuất hiện đúng 4 lần trong 12 chi, hai vòng Tương Sinh/Tương Khắc là song ánh và nghịch đảo của nhau, `relationTo` phân hoạch đúng 5 quan hệ; Tàng Can khớp cả hai nguồn và chính khí luôn trùng Ngũ Hành của chi; đúng Sửu và Tỵ được đánh cờ "thứ tự vai chưa thống nhất"; độ lệch thời điểm Tiết Khí được assert trực tiếp với hai mốc Lập Xuân đã công bố
- **AI Narrative** — pruning đúng thứ tự ưu tiên và ngân sách 8–20 signal (không bao giờ loại critical để lấy chỗ), prompt hệ thống chứa nguyên văn từng điều cấm của đặc tả, parser từ chối JSON hỏng/rỗng/kèm văn bản thừa, mọi nhánh lỗi provider (timeout, 429, 5xx, unavailable) đều rơi về fallback phi-AI dựng từ đúng dữ liệu tính toán — không throw, không render trống; provider OpenRouter được test bằng `MockRestServiceServer` giả HTTP (không gọi mạng thật); test tích hợp đầu-cuối gọi `POST`/`GET /api/v1/calculations/{id}/narrative` thật qua Spring context thật, AI tắt theo mặc định nên xác nhận đúng nhánh fallback thật, không phải mock

Test persistence chạy trên H2 ở chế độ tương thích PostgreSQL vì môi trường phát triển hiện không có Docker/PostgreSQL cục bộ. CI chạy thêm một job riêng đối chiếu cùng bộ test đó trên PostgreSQL thật (xem `.github/workflows/build.yml`). CI cũng có một job riêng (`web-verify`) cho `destiny-web` — typecheck, lint, và `next build` thật; trước đó frontend hoàn toàn không được CI kiểm dù README gọi hệ thống là một MVP có UI thật.

---

## Lịch Việt Nam

Hệ thống mặc định dùng **phương pháp lịch Việt Nam**, không phải lịch Trung Quốc.

Quy tắc múi giờ lịch sử được mô hình hóa theo **(ngày, vùng)** — không phải theo năm. Giai đoạn 1955–1975 đặc biệt phức tạp vì hai chính thể ban hành quy định riêng. Khi không có nguồn xác minh cho một trường hợp cụ thể, hệ thống ghi nhận `RESEARCH_REQUIRED` và **giữ nguyên tính bất định đó cho tới giao diện người dùng** — thay vì âm thầm chọn một giá trị mặc định hợp lý.

Phương pháp Trung Quốc có thể được triển khai như một methodology riêng có phiên bản, dùng để đối chiếu — nhưng không bao giờ âm thầm thay thế phương pháp Việt Nam.

---

## Giấy phép

Chưa xác định. Nguồn và giấy phép của dữ liệu bên thứ ba: xem [SOURCES.md](SOURCES.md).
