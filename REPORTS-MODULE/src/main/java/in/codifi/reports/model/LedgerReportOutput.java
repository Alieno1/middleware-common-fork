package in.codifi.reports.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class LedgerReportOutput {

    private List<LedgerReportData> listLedgerReport;
    private String deposit = "-";
    private String withdraw = "-";
    private String bills = "-";
    private String others = "-";
    private String virtualBlock = "-";
    private String reportDate = "";

}
