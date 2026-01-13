package in.codifi.reports.service.spec;

import in.codifi.reports.model.LedgerReportDetails;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface TechExcelServiceSpec {

    BigDecimal fetchVirtualBlockTechExcel(String clientCode, LocalDate fromDate, LocalDate toDate);

    LedgerReportDetails fetchLedgerDataFromTechExcel(LocalDate fromDate, LocalDate toDate, String clientCode, String segment, String reportExtension);
}
