package in.codifi.reports.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class FinancialYearsForReport {

    private String fyFullYearText = "";

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fyStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fyEndDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fyMarketStartDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate fyMarketEndDate;
}

