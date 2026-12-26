/**
 * Old pictures that open a volume. Every file is public domain or CC0; the
 * page each came from is in `source` and in SOURCES.md.
 */
export interface Tranh {
  src: string;
  width: number;
  height: number;
  alt: string;
  caption: string;
  source: string;
}

const COMMONS = "https://commons.wikimedia.org/wiki/File:";

/** The first opens the volume, the second its last part. */
export const TRANH: Record<string, Tranh[]> = {
  ZIWEI: [
    {
      src: "/tranh/tu-vi.webp", width: 1096, height: 1100,
      alt: "Bản đồ sao cổ vẽ tay, các chòm sao nối bằng nét mảnh quanh Bắc Cực",
      caption: "Vùng trời quanh sao Bắc Cực, trích bản đồ sao Đôn Hoàng, Trung Quốc, khoảng thế kỷ 7 đến 8.",
      source: COMMONS + "Dunhuang_star_map.jpg",
    },
  ],
  BAZI: [
    {
      src: "/tranh/bat-tu.webp", width: 908, height: 837,
      alt: "Tranh núi non màu xanh lục và xanh lam trên lụa ngả vàng",
      caption: "Thiên lý giang sơn đồ (trích đoạn đầu), Vương Hy Mạnh, đời Tống, năm 1113.",
      source: COMMONS + "Wang_Ximeng_-_A_Thousand_Li_of_River_(Start).jpg",
    },
    {
      src: "/tranh/bat-tu-van.webp", width: 1200, height: 784,
      alt: "Mặt nước mùa thu gợn sóng đều tới chân trời",
      caption: "Thu thủy hồi ba, trong tập Thủy đồ của Mã Viễn, đời Tống.",
      source: COMMONS + "Ma_Yuan_-_Water_Album_-_The_Waving_Surface_of_the_Autumn_Flood.jpg",
    },
  ],
  NUMEROLOGY_PYTHAGOREAN: [
    {
      src: "/tranh/than-so-hoc.webp", width: 882, height: 1100,
      alt: "Tranh khắc gỗ: nữ thần Số học đứng giữa hai người đang tính, một người dùng chữ số, một người dùng bàn tính",
      caption: "Nữ thần Số học đứng giữa Boethius và Pythagoras, tranh khắc trong Margarita philosophica, 1503.",
      source: COMMONS + "Houghton_Typ_520.03.736_-_Margarita_philosophica.jpg",
    },
  ],
  ICHING: [
    {
      src: "/tranh/kinh-dich.webp", width: 550, height: 632,
      alt: "Hình thái cực đen trắng, chung quanh là tên tám quẻ",
      caption: "Thiên địa tự nhiên Hà đồ, trong Lục thư bản nghĩa của Triệu Huy Khiêm, đời Minh.",
      source: COMMONS + "Bagua_Zhao_Huiqian.jpg",
    },
  ],
  FENGSHUI_KUA: [
    {
      src: "/tranh/bat-trach.webp", width: 1200, height: 1080,
      alt: "La bàn phong thủy tròn, nhiều vòng chữ vàng trên nền đen",
      caption: "La bàn phong thủy, hiện vật Wh.0075 của Bảo tàng Whipple, Cambridge.",
      source: COMMONS + "Luopan_-_Whipple_Wh.0075.jpg",
    },
  ],
  WESTERN_ASTROLOGY: [
    {
      src: "/tranh/chiem-tinh-2.webp", width: 1200, height: 1014,
      alt: "Bản đồ trời in màu: các hành tinh đi trên vòng hoàng đạo quanh Trái Đất",
      caption: "Bầu trời theo Aratus, trong Harmonia Macrocosmica của Andreas Cellarius, 1661.",
      source: COMMONS + "Cellarius_Harmonia_Macrocosmica_-_Planisphaerium_Arateum.jpg",
    },
    {
      src: "/tranh/chiem-tinh.webp", width: 1200, height: 1028,
      alt: "Sơ đồ thiên văn in màu với các vòng tròn đồng tâm",
      caption: "Giả thuyết Ptolemy về quỹ đạo hành tinh, cùng tập bản đồ, 1661.",
      source: COMMONS + "Cellarius_Harmonia_Macrocosmica_-_Hypothesis_Ptolemaica.jpg",
    },
  ],
};
