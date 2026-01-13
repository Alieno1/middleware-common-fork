package in.codifi.reports.model;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class TechExcelLedgerReportData {
    private String punchTime;
    private String voucherDate;
    private String cocd;
    private String narration;
    private String drAmt;
    private String crAmt;
    private String transType;
    private String billNo;
    private String exchange;

    private BigDecimal debit;
    private BigDecimal credit;
    private BigDecimal balance;

    private LocalDateTime entryDateTime;
    private LocalDateTime voucherDt;

    private boolean isBillDownloadAllowed;

}
