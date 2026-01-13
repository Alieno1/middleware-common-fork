package in.codifi.reports.model;

import java.time.LocalDate;

public class TechExcelContractNoteReportData {
    private String path;
    private String generateDateStr;
    private String docDateStr;
    private LocalDate generateDate;
    private LocalDate docDate;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getGenerateDateStr() {
        return generateDateStr;
    }

    public void setGenerateDateStr(String generateDateStr) {
        this.generateDateStr = generateDateStr;
    }

    public String getDocDateStr() {
        return docDateStr;
    }

    public void setDocDateStr(String docDateStr) {
        this.docDateStr = docDateStr;
    }

    public LocalDate getGenerateDate() {
        return generateDate;
    }

    public void setGenerateDate(LocalDate generateDate) {
        this.generateDate = generateDate;
    }

    public LocalDate getDocDate() {
        return docDate;
    }

    public void setDocDate(LocalDate docDate) {
        this.docDate = docDate;
    }
}
