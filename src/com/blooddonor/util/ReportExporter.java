package com.blooddonor.util;

import com.blooddonor.model.ReportData;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Exports generated database reports to CSV files.
 */
public final class ReportExporter {

    private ReportExporter() {
    }

    public static void exportToCsv(ReportData report, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.write(escapeCsv(report.getReportTitle()));
            writer.newLine();
            writer.write(escapeCsv(report.getSummaryLine()));
            writer.newLine();
            writer.newLine();
            writer.write(joinCsvRow(report.getColumns()));
            writer.newLine();
            for (List<String> row : report.getRows()) {
                writer.write(joinCsvRow(row));
                writer.newLine();
            }
        }
    }

    private static String joinCsvRow(List<String> cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(cells.get(i)));
        }
        return sb.toString();
    }

    private static String escapeCsv(String val) {
        if (val == null) {
            return "";
        }
        String escaped = val.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
