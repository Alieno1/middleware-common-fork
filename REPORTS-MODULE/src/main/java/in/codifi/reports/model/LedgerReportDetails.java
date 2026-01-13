package in.codifi.reports.model;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class LedgerReportDetails {

    private boolean isSuccess = true;
    private String message = "";
    private List<TechExcelLedgerReportData> listLedgerReport = new ArrayList<>();
    private String fyFullText;

}
