package in.codifi.reports.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TechExcelApiDetailsV1Result {

    private String apiCode;

    public String host;
    public String port;
    public String dataBaseName;
    public String userName;
    public String password;
    public String baseapi;
    public String baseurl;
    public String project;
    public String module;

    public LocalDate lastNthWorkingDate;
    public int currentFinancialYear;
    public int financialYear;
    public LocalDate nextNthWorkingDate;

    public String fyText;
    public String fyFullText;

}
