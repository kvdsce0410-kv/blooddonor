package com.blooddonor.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Aggregated report payload for Admin Reports and CSV export.
 */
public class ReportData {
    private String reportTitle;
    private Map<String, Integer> chartSeries = new LinkedHashMap<>();
    private List<String> columns = new ArrayList<>();
    private List<List<String>> rows = new ArrayList<>();
    private String summaryLine;

    public String getReportTitle() { return reportTitle; }
    public void setReportTitle(String reportTitle) { this.reportTitle = reportTitle; }

    public Map<String, Integer> getChartSeries() { return chartSeries; }
    public void setChartSeries(Map<String, Integer> chartSeries) { this.chartSeries = chartSeries; }

    public List<String> getColumns() { return columns; }
    public void setColumns(List<String> columns) { this.columns = columns; }

    public List<List<String>> getRows() { return rows; }
    public void setRows(List<List<String>> rows) { this.rows = rows; }

    public String getSummaryLine() { return summaryLine; }
    public void setSummaryLine(String summaryLine) { this.summaryLine = summaryLine; }
}
