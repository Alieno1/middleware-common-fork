package in.codifi.reports.controller;

import in.codifi.cache.model.ClinetInfoModel;
import in.codifi.reports.controller.spec.LedgerControllerSpec;
import in.codifi.reports.model.GenericResponse;
import in.codifi.reports.req.model.ClientCodeInput;
import in.codifi.reports.req.model.LedgerReqModel;
import in.codifi.reports.service.spec.LedgerServiceSpec;
import in.codifi.reports.utility.AppConstants;
import in.codifi.reports.utility.AppUtil;
import in.codifi.reports.utility.PrepareResponse;
import in.codifi.reports.utility.StringUtil;
import io.quarkus.logging.Log;
import org.jboss.resteasy.reactive.RestResponse;

import javax.inject.Inject;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

@Path("/ledger/v1")
public class LedgerController implements LedgerControllerSpec {

    @Inject
    AppUtil appUtil;

    @Inject
    PrepareResponse prepareResponse;

    @Inject
    LedgerServiceSpec ledgerService;

    @Override
    public RestResponse<GenericResponse> getLedgerReport(LedgerReqModel request) {
        Log.info("getLedgerReport request : "+ request);
        ClinetInfoModel info = appUtil.getClientInfo();
        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
            Log.error("Client info is null");
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
            return prepareResponse.prepareFailedResponse(AppConstants.GUEST_USER_ERROR);
        }
        return ledgerService.getLedgers(request);
    }

    @Override
    public Response downloadExcelLedgerReport(LedgerReqModel request) {
        Log.info("downloadExcelLedgerReport request : "+ request);
        ClinetInfoModel info = appUtil.getClientInfo();
        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
            Log.error("Client info is null");
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Unauthorized user")
                    .build();
        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
            Log.warn("Guest user attempted to download ledger");
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Guest users are not allowed to download ledger report")
                    .build();
        }
        try {
            byte[] fileStream = ledgerService.downloadExcelLedgerReport(request);

            if (fileStream == null || fileStream.length == 0) {
                Log.warn("Generated Excel file is empty");
                return Response.status(Response.Status.NO_CONTENT)
                        .entity("No data available to generate report")
                        .build();
            }
            return Response.ok(fileStream)
                    .type("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                    .header(
                            "Content-Disposition",
                            "attachment; filename=\"LedgerReport.xls\""
                    )
                    .build();
        } catch (Exception ex) {
            Log.error("Error while generating ledger Excel report", ex);

            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Failed to generate ledger report")
                    .build();
        }
    }

    @Override
    public RestResponse<GenericResponse> mailExcelLedgerReport(LedgerReqModel request) {
        Log.info("mailExcelLedgerReport request: "+ request);
        ClinetInfoModel info = appUtil.getClientInfo();
        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
            Log.error("Client info is null");
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
            return prepareResponse.prepareFailedResponse(AppConstants.GUEST_USER_ERROR);
        }

        try {
            return ledgerService.mailExcelLedgerReport(request);
        } catch (Exception ex) {
            Log.error("Error while mailing Excel ledger report", ex);
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        }
    }

    @Override
    public Response downloadPDFLedgerReport(LedgerReqModel request) {
        Log.info("Request : " + request.toString());
//        ClinetInfoModel info = appUtil.getClientInfo();
//        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
//            Log.error("Client info is null");
//            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
//        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
//            return prepareResponse.prepareFailedResponse(AppConstants.GUEST_USER_ERROR);
//        }
//        return ledgerService.downloadPDFLedgerReport(request);

        byte[] pdf = ledgerService.downloadPDFLedgerReport(request);

        return Response.ok(pdf)
//        return Response.ok(AppConstants.SUCCESS_STATUS)
                .header("Content-Disposition",
                        "attachment; filename=LedgerReport.pdf")
                .build();
    }

    @Override
    public RestResponse<GenericResponse> mailPDFLedgerReport(LedgerReqModel request) {
        Log.info("Request : "+ request);
        ClinetInfoModel info = appUtil.getClientInfo();
        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
            Log.error("Client info is null");
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
            return prepareResponse.prepareFailedResponse(AppConstants.GUEST_USER_ERROR);
        }
        return ledgerService.mailPDFLedgerReport(request);
    }

    @Override
    public Response downloadPDFContractBillsReport(LedgerReqModel request) {
        Log.info("Request : "+ request);
        ClinetInfoModel info = appUtil.getClientInfo();
        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
            Log.error("Client info is null");
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Unauthorized user")
                    .build();
        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
            Log.warn("Guest user attempted to download ledger");
            return Response.status(Response.Status.FORBIDDEN)
                    .entity("Guest users are not allowed to download ledger report")
                    .build();
        }
        return ledgerService.downloadPDFContractBillsReport(request);
    }

    @Override
    public RestResponse<GenericResponse> mailPDFContractBillsReport(LedgerReqModel request) {
        Log.info("mailPDFContractBillsReport Request : "+ request);
        ClinetInfoModel info = appUtil.getClientInfo();
        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
            Log.error("Client info is null");
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
            return prepareResponse.prepareFailedResponse(AppConstants.GUEST_USER_ERROR);
        }
        return ledgerService.mailPDFContractBillsReport(request);
    }

    @Override
    public RestResponse<GenericResponse> listReportSegmentsForClient(ClientCodeInput request) {
        Log.info("listReportSegmentsForClient Request : "+ request);
        ClinetInfoModel info = appUtil.getClientInfo();
        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
            Log.error("Client info is null");
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
            return prepareResponse.prepareFailedResponse(AppConstants.GUEST_USER_ERROR);
        }
        return ledgerService.listReportSegmentsForClient(request);
    }

    @Override
    public RestResponse<GenericResponse> listFinancialYearsForReport() {
        ClinetInfoModel info = appUtil.getClientInfo();
        if (info == null || StringUtil.isNullOrEmpty(info.getUserId())) {
            Log.error("Client info is null");
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        } else if (StringUtil.isNullOrEmpty(info.getUcc())) {
            return prepareResponse.prepareFailedResponse(AppConstants.GUEST_USER_ERROR);
        }
        return ledgerService.listFinancialYearsForReport();
    }

}
