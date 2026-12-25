package common;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Đọc và kiểm tra "Mẫu số 03 - bản nhập liệu" (.docx). Chỉ dùng JDK.
 *
 * Luồng xử lý trong parse():
 *   1. Mở file docx như file zip, lấy word/document.xml        (kiểm tra cấu trúc file)
 *   2. Phân tích XML, lấy giá trị từng ô theo w:tag             (đọc dữ liệu)
 *   3. Đối chiếu với ExamFields.ALL, kiểm tra độ dài            (kiểm tra độ dài)
 *   4. Kiểm tra file đúng mẫu: đủ số ô, có ho_ten               (kiểm tra đúng mẫu)
 *   5. validateContent(): kiểm tra giá trị từng trường          (kiểm tra nội dung)
 *
 * Kết quả: Map key -> giá trị (checkbox là "1"/"0", ô trống là "").
 * Lỗi nào cũng ném ExamFormException; message được hiển thị trực tiếp cho người dùng.
 */
public final class ExamFormParser {

    /** Thông báo chung khi file không đọc được hoặc không đúng mẫu. */
    public static final String MSG_UNREADABLE = "Không đọc được file";

    private static final String W = "http://schemas.openxmlformats.org/wordprocessingml/2006/main";
    private static final String W14 = "http://schemas.microsoft.com/office/word/2010/wordml";

    /** Số ô tối thiểu phải tìm thấy để coi là đúng mẫu (tổng cộng 28). Hạ số này để dễ tính hơn. */
    private static final int MIN_TAGS = 20;
    /** Giới hạn dung lượng word/document.xml sau khi giải nén (chống file zip bom). */
    private static final int MAX_XML_BYTES = 20 * 1024 * 1024;
    /** Giới hạn số entry trong file zip (chống file zip bom). */
    private static final int MAX_ZIP_ENTRIES = 2000;

    /** Ngày phải đúng dd/MM/yyyy, STRICT để loại ngày không tồn tại như 31/02/1948. */
    private static final DateTimeFormatter DMY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /** Lỗi hiển thị trực tiếp cho người dùng (controller đã bắt IllegalArgumentException). */
    public static class ExamFormException extends IllegalArgumentException {
        public ExamFormException(String message) {
            super(message);
        }
    }

    private ExamFormParser() {
    }

    // =====================================================================================
    // HÀM CHÍNH
    // =====================================================================================

    /** Đọc file docx, kiểm tra, rồi trả về 28 giá trị. File lỗi thì ném ExamFormException. */
    public static Map<String, String> parse(InputStream in) {
        try {
            // Bước 1: lấy word/document.xml; null = không phải docx hợp lệ
            byte[] xml = readDocumentXml(in);
            if (xml == null) {
                throw new ExamFormException(MSG_UNREADABLE);
            }

            // Bước 2: lấy giá trị của mọi ô (w:sdt) có gắn tag, lưu vào raw (tag -> giá trị)
            Document doc = parseXml(xml);
            Map<String, String> raw = new HashMap<>();
            NodeList sdts = doc.getElementsByTagNameNS(W, "sdt");
            for (int i = 0; i < sdts.getLength(); i++) {
                Element sdt = (Element) sdts.item(i);
                Element pr = firstChild(sdt, W, "sdtPr");
                Element tag = pr == null ? null : firstChild(pr, W, "tag");
                String key = tag == null ? null : tag.getAttributeNS(W, "val");
                if (key == null || key.isEmpty() || raw.containsKey(key)) {
                    continue; // ô không có tag, hoặc tag trùng (lấy ô đầu tiên)
                }
                raw.put(key, valueOf(sdt, pr));
            }

            // Bước 3: đối chiếu từng trường trong ExamFields.ALL, kiểm tra độ dài
            Map<String, String> out = new LinkedHashMap<>();
            int found = 0; // số ô tìm thấy trong file
            for (ExamFields.Field f : ExamFields.ALL) {
                String v = raw.get(f.getKey());
                if (v == null) {
                    // Một số trình soạn thảo (WPS...) làm mất ô khi người dùng gõ đè -> coi là trống
                    java.util.logging.Logger.getLogger(ExamFormParser.class.getName())
                            .warning("File thiếu ô: " + f.getKey());
                    out.put(f.getKey(), f.isCheck() ? "0" : "");
                    continue;
                }
                found++;
                if (v.length() > f.getMax()) {
                    throw new ExamFormException("Trường \"" + f.getLabel()
                            + "\" quá dài (tối đa " + f.getMax() + " ký tự).");
                }
                out.put(f.getKey(), v);
            }

            // Bước 4: file phải đúng mẫu (đủ ô và có họ tên), nếu không là file khác đổi đuôi .docx
            if (found < MIN_TAGS || !raw.containsKey("ho_ten")) {
                throw new ExamFormException(MSG_UNREADABLE);
            }

            // Bước 5: kiểm tra giá trị từng trường (ngày, CCCD, số đo, huyết áp...)
            validateContent(out);
            return out;
        } catch (ExamFormException e) {
            throw e; // lỗi đã có thông báo cho người dùng, giữ nguyên
        } catch (Exception e) {
            throw new ExamFormException(MSG_UNREADABLE); // lỗi bất ngờ (xml hỏng...) -> thông báo chung
        }
    }

    // =====================================================================================
    // KIỂM TRA NỘI DUNG (bước 5)
    // Quy tắc chung: ô để trống thì bỏ qua, chỉ riêng họ tên là bắt buộc.
    // Muốn đổi quy tắc thì sửa tại đây; muốn bỏ một quy tắc thì xóa dòng gọi tương ứng.
    // =====================================================================================

    /** Kiểm tra toàn bộ giá trị khi đọc file docx. */
    private static void validateContent(Map<String, String> m) {
        for (ExamFields.Field f : ExamFields.ALL) {
            checkValue(f.getKey(), m.get(f.getKey()));
        }
    }

    /**
     * Kiểm tra một trường khi bác sĩ sửa tay trên màn hình, cùng quy tắc với file docx.
     * Trả về giá trị đã chuẩn hóa để lưu (bỏ khoảng trắng đầu cuối; checkbox là "1"/"0").
     * Sai thì ném ExamFormException, message hiển thị trực tiếp cho người dùng.
     */
    public static String validateField(String key, String value) {
        ExamFields.Field f = null;
        for (ExamFields.Field x : ExamFields.ALL) {
            if (x.getKey().equals(key)) {
                f = x;
            }
        }
        if (f == null) {
            throw new ExamFormException("Trường không tồn tại.");
        }
        String v = value == null ? "" : value.trim();
        if (f.isCheck()) {
            return "1".equals(v) ? "1" : "0";
        }
        if (v.length() > f.getMax()) {
            throw new ExamFormException("Trường \"" + f.getLabel() + "\" quá dài (tối đa " + f.getMax() + " ký tự).");
        }
        checkValue(key, v);
        if (!v.isEmpty() && (key.equals("phan_loai_the_luc") || key.equals("phan_loai_suc_khoe"))) {
            v = "Loại " + v.replaceAll("\\D", "");
        }
        return v;
    }

    /** Quy tắc cho từng trường (key = tên cột trong health_exam_form). */
    private static void checkValue(String key, String raw) {
        String v = raw == null ? "" : raw.trim();
        switch (key) {
            case "ho_ten": // bắt buộc
                if (v.isEmpty()) {
                    bad(key, "không được để trống");
                }
                break;
            case "ngay_sinh": // đúng dd/mm/yyyy, không ở tương lai, từ năm 1900
            case "ngay_kham":
                date(key, v);
                break;
            case "gioi_tinh": // chỉ nhận đúng "Nam" hoặc "Nữ"
                if (!v.isEmpty() && !v.equals("Nam") && !v.equals("Nữ")) {
                    bad(key, "chỉ nhận Nam hoặc Nữ");
                }
                break;
            case "cccd": // 9 chữ số (CMND cũ) hoặc 12 chữ số (CCCD)
                if (!v.isEmpty() && !v.matches("\\d{9}|\\d{12}")) {
                    bad(key, "phải gồm 9 hoặc 12 chữ số");
                }
                break;
            case "chieu_cao": // cm
                number(key, v, 30, 250);
                break;
            case "can_nang": // kg
                number(key, v, 2, 300);
                break;
            case "bmi":
                number(key, v, 5, 80);
                break;
            case "mach": // lần/phút
                number(key, v, 20, 250);
                break;
            case "huyet_ap": // dạng tâm thu/tâm trương, ví dụ 120/80
                bloodPressure(key, v);
                break;
            case "phan_loai_the_luc":   // Loại 1 đến Loại 5
            case "phan_loai_suc_khoe":
                if (!v.isEmpty() && !v.matches("(Loại\\s*)?[1-5]")) {
                    bad(key, "chỉ nhận Loại 1 đến Loại 5");
                }
                break;
            default:
                break;
        }
    }

    /** Kiểm tra ngày dd/MM/yyyy. */
    private static void date(String key, String v) {
        if (v.isEmpty()) {
            return;
        }
        try {
            LocalDate d = LocalDate.parse(v, DMY);
            if (d.isAfter(LocalDate.now()) || d.getYear() < 1900) {
                bad(key, "không hợp lệ (không được ở tương lai, từ năm 1900)");
            }
        } catch (DateTimeParseException e) {
            bad(key, "phải có dạng dd/mm/yyyy, ví dụ 25/07/1948");
        }
    }

    /** Kiểm tra số trong khoảng [min, max]; chấp nhận cả dấu phẩy thập phân (65,5). */
    private static void number(String key, String v, int min, int max) {
        if (v.isEmpty()) {
            return;
        }
        try {
            double d = Double.parseDouble(v.replace(',', '.'));
            if (d < min || d > max) {
                bad(key, "phải từ " + min + " đến " + max);
            }
        } catch (NumberFormatException e) {
            bad(key, "phải là số");
        }
    }

    /** Huyết áp dạng "tâm thu/tâm trương", tâm thu phải lớn hơn tâm trương. */
    private static void bloodPressure(String key, String v) {
        if (v.isEmpty()) {
            return;
        }
        if (!v.matches("\\d{2,3}\\s*/\\s*\\d{2,3}")) {
            bad(key, "phải có dạng tâm thu/tâm trương, ví dụ 120/80");
        }
        String[] p = v.split("\\s*/\\s*");
        if (Integer.parseInt(p[0]) <= Integer.parseInt(p[1])) {
            bad(key, "có số tâm thu phải lớn hơn tâm trương");
        }
    }

    /** Ném lỗi kèm tên trường (lấy từ ExamFields) để người dùng biết sửa ô nào. */
    private static void bad(String key, String why) {
        String label = key;
        for (ExamFields.Field f : ExamFields.ALL) {
            if (f.getKey().equals(key)) {
                label = f.getLabel();
            }
        }
        throw new ExamFormException("Trường \"" + label + "\" " + why + ".");
    }

    // =====================================================================================
    // ĐỌC FILE DOCX (bước 1-2)
    // =====================================================================================

    /** Mở docx như file zip và trả về nội dung word/document.xml; null nếu không có hoặc quá giới hạn. */
    private static byte[] readDocumentXml(InputStream in) throws IOException {
        try (ZipInputStream zin = new ZipInputStream(in)) {
            ZipEntry e;
            int count = 0;
            while ((e = zin.getNextEntry()) != null) {
                if (++count > MAX_ZIP_ENTRIES) {
                    return null;
                }
                if ("word/document.xml".equals(e.getName())) {
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = zin.read(buf)) > 0) {
                        bos.write(buf, 0, n);
                        if (bos.size() > MAX_XML_BYTES) {
                            return null;
                        }
                    }
                    return bos.toByteArray();
                }
            }
        }
        return null;
    }

    /** Phân tích XML an toàn: cấm DOCTYPE, tắt XInclude và thực thể ngoài để chống tấn công XXE. */
    private static Document parseXml(byte[] xml) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setXIncludeAware(false);
        f.setExpandEntityReferences(false);
        return f.newDocumentBuilder().parse(new ByteArrayInputStream(xml));
    }

    /**
     * Lấy giá trị của một ô nhập liệu:
     *   - checkbox: "1" nếu đã tích, "0" nếu chưa
     *   - ô còn chữ gợi ý (placeholder) hoặc chỉ có dấu chấm: coi là trống
     *   - ô khác (văn bản, dropdown): ghép các đoạn chữ lại
     */
    private static String valueOf(Element sdt, Element pr) {
        Element cb = pr == null ? null : firstChild(pr, W14, "checkbox");
        if (cb != null) {
            Element checked = firstChild(cb, W14, "checked");
            String v = checked == null ? "" : checked.getAttributeNS(W14, "val");
            return ("1".equals(v) || "true".equalsIgnoreCase(v)) ? "1" : "0";
        }
        if (pr != null && firstChild(pr, W, "showingPlcHdr") != null) {
            return ""; // Word đánh dấu ô vẫn đang hiện chữ gợi ý
        }
        Element content = firstChild(sdt, W, "sdtContent");
        StringBuilder sb = new StringBuilder();
        if (content != null) {
            collect(content, sb);
        }
        String s = sb.toString().replace('\u00A0', ' ').trim(); // đổi dấu cách không ngắt dòng thành dấu cách thường
        if (s.matches("[.…\\s]*")) { // chỉ còn dấu chấm = chưa điền
            return "";
        }
        return s;
    }

    /** Ghép chữ trong ô: w:t là chữ, w:br / w:cr là xuống dòng, hết một đoạn w:p thì xuống dòng. */
    private static void collect(Node n, StringBuilder sb) {
        for (Node c = n.getFirstChild(); c != null; c = c.getNextSibling()) {
            if (c.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            String ln = c.getLocalName();
            if (W.equals(c.getNamespaceURI()) && "t".equals(ln)) {
                sb.append(c.getTextContent());
            } else if (W.equals(c.getNamespaceURI()) && ("br".equals(ln) || "cr".equals(ln))) {
                sb.append('\n');
            } else if (W.equals(c.getNamespaceURI()) && "p".equals(ln)) {
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
                    sb.append('\n');
                }
                collect(c, sb);
            } else {
                collect(c, sb);
            }
        }
    }

    /** Tìm phần tử con trực tiếp đầu tiên theo namespace và tên. */
    private static Element firstChild(Element parent, String ns, String name) {
        for (Node c = parent.getFirstChild(); c != null; c = c.getNextSibling()) {
            if (c.getNodeType() == Node.ELEMENT_NODE && ns.equals(c.getNamespaceURI()) && name.equals(c.getLocalName())) {
                return (Element) c;
            }
        }
        return null;
    }
}