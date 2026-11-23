package pe.edu.upeu.bomerp.pdf;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class PdfUtil {
    public static String generar(String titulo, List<String> lineas, String destinoPath) throws IOException {
        java.io.File file = new java.io.File(destinoPath);
        file.getParentFile().mkdirs();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // Build objects
        StringBuilder obj1 = new StringBuilder("1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        StringBuilder obj2 = new StringBuilder("2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        StringBuilder content = new StringBuilder();
        content.append("BT\n/F1 12 Tf\n50 750 Td\n");
        content.append("(").append(escape(titulo)).append(") Tj\n");
        for (String l : lineas) {
            content.append("0 -16 Td\n(").append(escape(l)).append(") Tj\n");
        }
        content.append("ET\n");
        byte[] contentBytes = content.toString().getBytes(StandardCharsets.ISO_8859_1);
        StringBuilder obj5head = new StringBuilder("5 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n");
        byte[] obj5headBytes = obj5head.toString().getBytes(StandardCharsets.ISO_8859_1);
        byte[] obj5tail = "\nendstream\nendobj\n".getBytes(StandardCharsets.ISO_8859_1);
        StringBuilder obj3 = new StringBuilder("3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");
        StringBuilder obj4 = new StringBuilder("4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");

        // offsets
        byte[] header = "%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1);
        baos.write(header);
        long off1 = baos.size(); baos.write(obj1.toString().getBytes(StandardCharsets.ISO_8859_1));
        long off2 = baos.size(); baos.write(obj2.toString().getBytes(StandardCharsets.ISO_8859_1));
        long off3 = baos.size(); baos.write(obj3.toString().getBytes(StandardCharsets.ISO_8859_1));
        long off4 = baos.size(); baos.write(obj4.toString().getBytes(StandardCharsets.ISO_8859_1));
        long off5 = baos.size(); baos.write(obj5headBytes); baos.write(contentBytes); baos.write(obj5tail);

        long xrefPos = baos.size();
        StringBuilder xref = new StringBuilder();
        xref.append("xref\n0 6\n");
        xref.append(String.format("%010d %s\n", 0, "65535 f"));
        xref.append(String.format("%010d %s\n", off1, "00000 n"));
        xref.append(String.format("%010d %s\n", off2, "00000 n"));
        xref.append(String.format("%010d %s\n", off3, "00000 n"));
        xref.append(String.format("%010d %s\n", off4, "00000 n"));
        xref.append(String.format("%010d %s\n", off5, "00000 n"));
        xref.append("trailer\n<< /Size 6 /Root 1 0 R >>\n");
        xref.append("startxref\n").append(xrefPos).append("\n%%EOF\n");
        baos.write(xref.toString().getBytes(StandardCharsets.ISO_8859_1));

        try (FileOutputStream fos = new FileOutputStream(file)) {
            baos.writeTo(fos);
        }
        return file.getName();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }
}