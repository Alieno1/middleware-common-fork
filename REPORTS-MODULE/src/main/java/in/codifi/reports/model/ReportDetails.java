package in.codifi.reports.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportDetails {

    private String clientCode;
    private String clientName;
    private String subBrokerCode;
    private String rmCode;
    private String branchCode;
    private String address;
    private String reportName;
    private String segment;
    private String year;
    private String fromAndToDate;
    private String reportAsOnDate;
    private String familyGroup;
    private String email;
    private String clientMobileNo;
    private String boid;
}