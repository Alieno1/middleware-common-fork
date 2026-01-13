package in.codifi.reports.controller.spec;

import in.codifi.reports.model.GenericResponse;
import in.codifi.reports.req.model.ClientCodeInput;
import in.codifi.reports.req.model.LedgerReqModel;
import org.jboss.resteasy.reactive.RestResponse;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

public interface LedgerControllerSpec {

    @Path("/listLedgerReport")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public RestResponse<GenericResponse> getLedgerReport(LedgerReqModel requestModel);

    @Path("/downloadExcelLedgerReport")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public Response downloadExcelLedgerReport(LedgerReqModel requestModel);

    @Path("/mailExcelLedgerReport")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public RestResponse<GenericResponse> mailExcelLedgerReport(LedgerReqModel requestModel);

    @Path("/downloadPDFLedgerReport")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces("application/pdf")
    public Response downloadPDFLedgerReport(LedgerReqModel requestModel);

    @Path("/mailPDFLedgerReport")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public RestResponse<GenericResponse> mailPDFLedgerReport(LedgerReqModel requestModel);

    @Path("/downloadPDFContractBillsReport")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    public Response downloadPDFContractBillsReport(LedgerReqModel requestModel);

    @Path("/mailPDFContractBillsReport")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public RestResponse<GenericResponse> mailPDFContractBillsReport(LedgerReqModel requestModel);

    @Path("/listReportSegmentsForClient")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public RestResponse<GenericResponse> listReportSegmentsForClient(ClientCodeInput requestModel);

    @Path("/listFinancialYearsForReport")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public RestResponse<GenericResponse> listFinancialYearsForReport();

}
