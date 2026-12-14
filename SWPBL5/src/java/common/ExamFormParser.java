package common;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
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

public final class ExamFormParser {

    public static final String MSG_UNREADABLE = "Không đọc được file";
    private static final String W = "http://schemas.openxmlformats.org/wordprocessingml/2006/main";
    private static final String W14 = "http://schemas.microsoft.com/office/word/2010/wordml";
    private static final int MAX_XML_BYTES = 20 * 1024 * 1024;
    /** Số ô tối thiểu phải có để coi là đúng mẫu (tổng 28). */
    private static final int MIN_TAGS = 20;

    /** Controller đã bắt IllegalArgumentException nên message tự hiện ra form. */
    public static class ExamFormException extends IllegalArgumentException {
        public ExamFormException(String message) {
            super(message);
        }
    }

    private ExamFormParser() {
    }

    public static Map<String, String> parse(InputStream in) {
        try {
            byte[] xml = readDocumentXml(in);
            if (xml == null) {
                throw new ExamFormException(MSG_UNREADABLE);
            }
            Document doc = parseXml(xml);
            Map<String, String> raw = new HashMap<>();
            NodeList sdts = doc.getElementsByTagNameNS(W, "sdt");
            for (int i = 0; i < sdts.getLength(); i++) {
                Element sdt = (Element) sdts.item(i);
                Element pr = firstChild(sdt, W, "sdtPr");
                Element tag = pr == null ? null : firstChild(pr, W, "tag");
                String key = tag == null ? null : tag.getAttributeNS(W, "val");
                if (key == null || key.isEmpty() || raw.containsKey(key)) {
                    continue;
                }
                raw.put(key, valueOf(sdt, pr));
            }
            Map<String, String> out = new LinkedHashMap<>();
            int found = 0;
            for (ExamFields.Field f : ExamFields.ALL) {
                String v = raw.get(f.getKey());
                if (v == null) { // một số trình soạn thảo (WPS...) làm mất ô khi người dùng gõ đè -> coi là trống
                    java.util.logging.Logger.getLogger(ExamFormParser.class.getName())
                            .warning("File thiếu ô: " + f.getKey());
                    out.put(f.getKey(), f.isCheck() ? "0" : "");
                    continue;
                }
                found++;
                if (v.length() > f.getMax()) {
                    throw new ExamFormException("Trường \"" + f.getLabel() + "\" quá dài (tối đa " + f.getMax() + " ký tự).");
                }
                out.put(f.getKey(), v);
            }
            if (found < MIN_TAGS || !raw.containsKey("ho_ten")) {
                throw new ExamFormException(MSG_UNREADABLE); // không phải mẫu nhập liệu
            }
            return out;
        } catch (ExamFormException e) {
            throw e;
        } catch (Exception e) {
            throw new ExamFormException(MSG_UNREADABLE);
        }
    }

    private static byte[] readDocumentXml(InputStream in) throws IOException {
        try (ZipInputStream zin = new ZipInputStream(in)) {
            ZipEntry e;
            int count = 0;
            while ((e = zin.getNextEntry()) != null) {
                if (++count > 2000) {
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

    private static Document parseXml(byte[] xml) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        f.setXIncludeAware(false);
        f.setExpandEntityReferences(false);
        return f.newDocumentBuilder().parse(new ByteArrayInputStream(xml));
    }

    private static String valueOf(Element sdt, Element pr) {
        Element cb = pr == null ? null : firstChild(pr, W14, "checkbox");
        if (cb != null) {
            Element checked = firstChild(cb, W14, "checked");
            String v = checked == null ? "" : checked.getAttributeNS(W14, "val");
            return ("1".equals(v) || "true".equalsIgnoreCase(v)) ? "1" : "0";
        }
        if (pr != null && firstChild(pr, W, "showingPlcHdr") != null) {
            return "";
        }
        Element content = firstChild(sdt, W, "sdtContent");
        StringBuilder sb = new StringBuilder();
        if (content != null) {
            collect(content, sb);
        }
        String s = sb.toString().replace('\u00A0', ' ').trim();
        if (s.matches("[.\u2026\\s]*")) {
            return "";
        }
        return s;
    }

    private static void collect(Node n, StringBuilder sb) {
        for (Node c = n.getFirstChild(); c != null; c = c.getNextSibling()) {
            if (c.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            String ln = c.getLocalName();
            boolean inW = W.equals(c.getNamespaceURI());
            if (inW && "t".equals(ln)) {
                sb.append(c.getTextContent());
            } else if (inW && ("br".equals(ln) || "cr".equals(ln))) {
                sb.append('\n');
            } else if (inW && "p".equals(ln)) {
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
                    sb.append('\n');
                }
                collect(c, sb);
            } else {
                collect(c, sb);
            }
        }
    }

    private static Element firstChild(Element parent, String ns, String name) {
        for (Node c = parent.getFirstChild(); c != null; c = c.getNextSibling()) {
            if (c.getNodeType() == Node.ELEMENT_NODE && ns.equals(c.getNamespaceURI()) && name.equals(c.getLocalName())) {
                return (Element) c;
            }
        }
        return null;
    }
}