package common;

import java.util.Collections;
import java.util.List;

public final class ExamFields {

    public static final class Field {
        private final String key, label, group;
        private final boolean check;
        private final int max;

        Field(String key, String label, String group, boolean check, int max) {
            this.key = key; this.label = label; this.group = group; this.check = check; this.max = max;
        }
        public String getKey() { return key; }
        public String getLabel() { return label; }
        public String getGroup() { return group; }
        public boolean isCheck() { return check; }
        public int getMax() { return max; }
    }

    public static final List<Field> ALL = Collections.unmodifiableList(java.util.Arrays.asList(
            new Field("ho_ten", "Họ và tên", "I. Thông tin hành chính", false, 100),
            new Field("ngay_sinh", "Ngày sinh (dd/mm/yyyy)", "I. Thông tin hành chính", false, 20),
            new Field("gioi_tinh", "Giới tính", "I. Thông tin hành chính", false, 10),
            new Field("cccd", "CCCD/CMND", "I. Thông tin hành chính", false, 20),
            new Field("dia_chi", "Địa chỉ thường trú", "I. Thông tin hành chính", false, 255),
            new Field("ts_tang_huyet_ap", "Tăng huyết áp", "II. Tiền sử bệnh", true, 1),
            new Field("ts_dai_thao_duong", "Đái tháo đường", "II. Tiền sử bệnh", true, 1),
            new Field("ts_tim_mach", "Bệnh tim mạch", "II. Tiền sử bệnh", true, 1),
            new Field("ts_than_kinh", "Bệnh thần kinh / sa sút trí tuệ", "II. Tiền sử bệnh", true, 1),
            new Field("thuoc_dang_dung", "Thuốc đang sử dụng", "II. Tiền sử bệnh", false, 1000),
            new Field("chieu_cao", "Chiều cao (cm)", "III. Thể lực", false, 10),
            new Field("can_nang", "Cân nặng (kg)", "III. Thể lực", false, 10),
            new Field("bmi", "BMI", "III. Thể lực", false, 10),
            new Field("mach", "Mạch (lần/phút)", "III. Thể lực", false, 10),
            new Field("huyet_ap", "Huyết áp (mmHg)", "III. Thể lực", false, 20),
            new Field("phan_loai_the_luc", "Phân loại thể lực", "III. Thể lực", false, 10),
            new Field("tuan_hoan", "Tuần hoàn", "IV. Khám lâm sàng", false, 500),
            new Field("ho_hap", "Hô hấp", "IV. Khám lâm sàng", false, 500),
            new Field("tieu_hoa", "Tiêu hóa", "IV. Khám lâm sàng", false, 500),
            new Field("than_kinh", "Thần kinh - tâm thần", "IV. Khám lâm sàng", false, 500),
            new Field("co_xuong_khop", "Cơ xương khớp", "IV. Khám lâm sàng", false, 500),
            new Field("duong_huyet", "Đường huyết (mmol/L)", "V. Cận lâm sàng", false, 20),
            new Field("cong_thuc_mau", "Công thức máu", "V. Cận lâm sàng", false, 500),
            new Field("nuoc_tieu", "Nước tiểu", "V. Cận lâm sàng", false, 500),
            new Field("phan_loai_suc_khoe", "Phân loại sức khỏe", "VI. Kết luận", false, 10),
            new Field("ket_luan", "Kết luận", "VI. Kết luận", false, 1000),
            new Field("bac_si_kham", "Bác sĩ khám", "VI. Kết luận", false, 100),
            new Field("ngay_kham", "Ngày khám (dd/mm/yyyy)", "VI. Kết luận", false, 20)
    ));

    private ExamFields() {
    }
}