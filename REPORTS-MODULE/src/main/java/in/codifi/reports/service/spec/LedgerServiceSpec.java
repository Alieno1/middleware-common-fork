package in.codifi.reports.service.spec;

import in.codifi.reports.model.GenericResponse;
import in.codifi.reports.req.model.ClientCodeInput;
import in.codifi.reports.req.model.LedgerReqModel;
import org.jboss.resteasy.reactive.RestResponse;

import javax.ws.rs.core.Response;

public interface LedgerServiceSpec {

    RestResponse<GenericResponse> getLedgers(LedgerReqModel requestModel);

    byte[] downloadExcelLedgerReport(LedgerReqModel request);

    RestResponse<GenericResponse> mailExcelLedgerReport(LedgerReqModel request);

    byte[] downloadPDFLedgerReport(LedgerReqModel request);

    RestResponse<GenericResponse> mailPDFLedgerReport(LedgerReqModel request);

    Response downloadPDFContractBillsReport(LedgerReqModel request);

    RestResponse<GenericResponse> mailPDFContractBillsReport(LedgerReqModel request);

    RestResponse<GenericResponse> listReportSegmentsForClient(ClientCodeInput request);

    RestResponse<GenericResponse> listFinancialYearsForReport();
}