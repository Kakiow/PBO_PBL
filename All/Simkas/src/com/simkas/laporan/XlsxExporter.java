package com.simkas.laporan;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Penulis XLSX minimal untuk laporan SIMKAS, tanpa pustaka pihak ketiga.
 * Struktur OOXML, gaya sel, penggabungan sel, dan panel beku mengikuti
 * includes/xlsx.php sehingga berkas yang dihasilkan setara.
 */
public final class XlsxExporter {

    private static final DateTimeFormatter WAKTU = DateTimeFormatter
        .ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
        .withZone(ZoneOffset.UTC);

    private XlsxExporter() {
    }

    public static void tulis(Laporan laporan, Path tujuan) throws IOException {
        Map<String, String> entri = new LinkedHashMap<>();
        entri.put("[Content_Types].xml", contentTypes());
        entri.put("_rels/.rels", rels());
        entri.put("docProps/core.xml", core(laporan.getMeta()));
        entri.put("docProps/app.xml", app());
        entri.put("xl/workbook.xml", workbook());
        entri.put("xl/_rels/workbook.xml.rels", workbookRels());
        entri.put("xl/styles.xml", styles());
        entri.put("xl/worksheets/sheet1.xml", sheet(laporan));

        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(buffer, StandardCharsets.UTF_8)) {
            for (Map.Entry<String, String> item : entri.entrySet()) {
                zip.putNextEntry(new ZipEntry(item.getKey()));
                zip.write(item.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }

        Files.write(tujuan, buffer.toByteArray());
    }

    private static String sheet(Laporan laporan) {
        Meta meta = laporan.getMeta();
        List<String> rows = new ArrayList<>();
        List<String> merges = new ArrayList<>(List.of("A1:F1", "A2:F2", "A3:F3", "A4:F4", "A6:F6"));

        rows.add(baris(1, teks("A1", meta.getJudul().toUpperCase(), 1), 28));
        rows.add(baris(2, teks("A2", meta.getGrup(), 2), 20));
        rows.add(baris(3, teks("A3", "Periode " + meta.getPeriode(), 3), null));
        rows.add(baris(4, teks("A4", "Dicetak pada " + meta.getDicetak() + " oleh " + meta.getOleh(), 3), null));
        rows.add(baris(6, teks("A6", "Ringkasan", 4), null));

        Ringkasan ringkasan = laporan.getRingkasan();
        String[] label = {"Pemasukan", "Pengeluaran", "Saldo"};
        BigDecimal[] nilai = {ringkasan.getPemasukan(), ringkasan.getPengeluaran(), ringkasan.getSaldo()};
        int[][] gaya = {{5, 6}, {5, 6}, {12, 13}};

        int nomor = 7;
        for (int i = 0; i < label.length; i++) {
            StringBuilder sel = new StringBuilder();
            sel.append(teks("A" + nomor, label[i], gaya[i][0]));
            for (String kolom : new String[]{"B", "C", "D", "E"}) {
                sel.append(kosong(kolom + nomor, gaya[i][0]));
            }
            sel.append(angka("F" + nomor, nilai[i], gaya[i][1]));
            rows.add(baris(nomor, sel.toString(), null));
            nomor++;
        }

        String[] judulKolom = {"No", "Tanggal", "Deskripsi", "Kategori", "Jenis", "Jumlah"};
        StringBuilder kepala = new StringBuilder();
        for (int i = 0; i < judulKolom.length; i++) {
            kepala.append(teks(sel(i, 11), judulKolom[i], 7));
        }
        rows.add(baris(11, kepala.toString(), null));

        nomor = 12;
        int terakhir;
        List<Transaksi> daftar = laporan.getBaris();
        if (daftar.isEmpty()) {
            rows.add(baris(nomor, teks("A" + nomor, "Tidak ada transaksi pada periode ini.", 11), null));
            merges.add("A" + nomor + ":F" + nomor);
            terakhir = nomor;
        } else {
            int urut = 1;
            for (Transaksi item : daftar) {
                String sel = angka("A" + nomor, BigDecimal.valueOf(urut), 9)
                    + teks("B" + nomor, Format.tanggalId(item.getTanggalTransaksi()), 9)
                    + teks("C" + nomor, item.getDeskripsiAtauKategori(), 8)
                    + teks("D" + nomor, item.getNamaKategori(), 8)
                    + teks("E" + nomor, item.getJenis(), 9)
                    + angka("F" + nomor, item.getJumlah(), 10);
                rows.add(baris(nomor, sel, null));
                nomor++;
                urut++;
            }
            terakhir = nomor - 1;
        }

        StringBuilder mergeXml = new StringBuilder("<mergeCells count=\"" + merges.size() + "\">");
        for (String merge : merges) {
            mergeXml.append("<mergeCell ref=\"").append(merge).append("\"/>");
        }
        mergeXml.append("</mergeCells>");

        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<sheetPr><pageSetUpPr fitToPage=\"1\"/></sheetPr>"
            + "<dimension ref=\"A1:F" + terakhir + "\"/>"
            + "<sheetViews><sheetView tabSelected=\"1\" workbookViewId=\"0\">"
            + "<pane ySplit=\"11\" topLeftCell=\"A12\" activePane=\"bottomLeft\" state=\"frozen\"/>"
            + "</sheetView></sheetViews>"
            + "<sheetFormatPr defaultRowHeight=\"15\"/>"
            + "<cols>"
            + "<col min=\"1\" max=\"1\" width=\"6\" customWidth=\"1\"/>"
            + "<col min=\"2\" max=\"2\" width=\"16\" customWidth=\"1\"/>"
            + "<col min=\"3\" max=\"3\" width=\"44\" customWidth=\"1\"/>"
            + "<col min=\"4\" max=\"4\" width=\"24\" customWidth=\"1\"/>"
            + "<col min=\"5\" max=\"5\" width=\"15\" customWidth=\"1\"/>"
            + "<col min=\"6\" max=\"6\" width=\"17\" customWidth=\"1\"/>"
            + "</cols>"
            + "<sheetData>" + String.join("", rows) + "</sheetData>"
            + mergeXml
            + "<pageMargins left=\"0.5\" right=\"0.5\" top=\"0.6\" bottom=\"0.6\" header=\"0.3\" footer=\"0.3\"/>"
            + "<pageSetup paperSize=\"9\" orientation=\"portrait\" fitToWidth=\"1\" fitToHeight=\"0\"/>"
            + "</worksheet>";
    }

    private static String teks(String sel, String isi, int gaya) {
        return "<c r=\"" + sel + "\" s=\"" + gaya + "\" t=\"inlineStr\"><is><t xml:space=\"preserve\">"
            + escape(isi) + "</t></is></c>";
    }

    private static String angka(String sel, BigDecimal nilai, int gaya) {
        return "<c r=\"" + sel + "\" s=\"" + gaya + "\"><v>" + Format.angkaXlsx(nilai) + "</v></c>";
    }

    private static String kosong(String sel, int gaya) {
        return "<c r=\"" + sel + "\" s=\"" + gaya + "\"/>";
    }

    private static String baris(int nomor, String sel, Integer tinggi) {
        String attr = tinggi != null ? " ht=\"" + tinggi + "\" customHeight=\"1\"" : "";
        return "<row r=\"" + nomor + "\"" + attr + ">" + sel + "</row>";
    }

    private static String sel(int kolom, int baris) {
        return String.valueOf((char) ('A' + kolom)) + baris;
    }

    private static String styles() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
            + "<numFmts count=\"1\"><numFmt numFmtId=\"164\" formatCode='\"Rp\"#,##0;[Red]-\"Rp\"#,##0'/></numFmts>"
            + "<fonts count=\"6\">"
            + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"16\"/><color rgb=\"FF263D66\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"12\"/><color rgb=\"FF1F2430\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"10\"/><color rgb=\"FF1F2430\"/><name val=\"Calibri\"/></font>"
            + "<font><b/><sz val=\"10\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font>"
            + "<font><i/><sz val=\"9\"/><color rgb=\"FF636A76\"/><name val=\"Calibri\"/></font>"
            + "</fonts>"
            + "<fills count=\"4\">"
            + "<fill><patternFill patternType=\"none\"/></fill>"
            + "<fill><patternFill patternType=\"gray125\"/></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF263D66\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FFEEF1F6\"/><bgColor indexed=\"64\"/></patternFill></fill>"
            + "</fills>"
            + "<borders count=\"2\">"
            + "<border><left/><right/><top/><bottom/><diagonal/></border>"
            + "<border><left style=\"thin\"><color rgb=\"FFB7BEC9\"/></left><right style=\"thin\"><color rgb=\"FFB7BEC9\"/></right>"
            + "<top style=\"thin\"><color rgb=\"FFB7BEC9\"/></top><bottom style=\"thin\"><color rgb=\"FFB7BEC9\"/></bottom><diagonal/></border>"
            + "</borders>"
            + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
            + "<cellXfs count=\"14\">"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
            + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"2\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyAlignment=\"1\"><alignment horizontal=\"center\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"3\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/>"
            + "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>"
            + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"right\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"4\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyAlignment=\"1\"><alignment vertical=\"center\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
            + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyNumberFormat=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"right\" vertical=\"center\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"5\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"center\" vertical=\"center\"/></xf>"
            + "<xf numFmtId=\"0\" fontId=\"3\" fillId=\"3\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\"/>"
            + "<xf numFmtId=\"164\" fontId=\"3\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyNumberFormat=\"1\" applyBorder=\"1\" applyAlignment=\"1\"><alignment horizontal=\"right\"/></xf>"
            + "</cellXfs>"
            + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
            + "</styleSheet>";
    }

    private static String contentTypes() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
            + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
            + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
            + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
            + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
            + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
            + "<Override PartName=\"/docProps/core.xml\" ContentType=\"application/vnd.openxmlformats-package.core-properties+xml\"/>"
            + "<Override PartName=\"/docProps/app.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.extended-properties+xml\"/>"
            + "</Types>";
    }

    private static String rels() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
            + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties\" Target=\"docProps/core.xml\"/>"
            + "<Relationship Id=\"rId3\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties\" Target=\"docProps/app.xml\"/>"
            + "</Relationships>";
    }

    private static String workbook() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\""
            + " xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
            + "<sheets><sheet name=\"Laporan Kas\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
            + "</workbook>";
    }

    private static String workbookRels() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
            + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
            + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
            + "</Relationships>";
    }

    private static String core(Meta meta) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<cp:coreProperties xmlns:cp=\"http://schemas.openxmlformats.org/package/2006/metadata/core-properties\""
            + " xmlns:dc=\"http://purl.org/dc/elements/1.1/\" xmlns:dcterms=\"http://purl.org/dc/terms/\""
            + " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\">"
            + "<dc:title>" + escape(meta.getJudul()) + "</dc:title>"
            + "<dc:creator>SIMKAS</dc:creator><cp:lastModifiedBy>SIMKAS</cp:lastModifiedBy>"
            + "<dcterms:created xsi:type=\"dcterms:W3CDTF\">" + WAKTU.format(Instant.now()) + "</dcterms:created>"
            + "</cp:coreProperties>";
    }

    private static String app() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
            + "<Properties xmlns=\"http://schemas.openxmlformats.org/officeDocument/2006/extended-properties\""
            + " xmlns:vt=\"http://schemas.openxmlformats.org/officeDocument/2006/docPropsVTypes\">"
            + "<Application>SIMKAS</Application>"
            + "</Properties>";
    }

    private static String escape(String teks) {
        if (teks == null) {
            return "";
        }
        StringBuilder hasil = new StringBuilder(teks.length());
        for (int i = 0; i < teks.length(); i++) {
            char huruf = teks.charAt(i);
            switch (huruf) {
                case '&' -> hasil.append("&amp;");
                case '<' -> hasil.append("&lt;");
                case '>' -> hasil.append("&gt;");
                case '"' -> hasil.append("&quot;");
                default -> hasil.append(huruf);
            }
        }
        return hasil.toString();
    }
}
