package in.codifi.reports.service;

import in.codifi.reports.model.*;
import in.codifi.reports.repository.LedgerRepository;
import in.codifi.reports.req.model.ClientCodeInput;
import in.codifi.reports.req.model.LedgerReqModel;
import in.codifi.reports.service.spec.LedgerServiceSpec;
import in.codifi.reports.service.spec.TechExcelServiceSpec;
import in.codifi.reports.utility.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.resteasy.reactive.RestResponse;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.core.Response;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.BreakIterator;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.jfree.util.Log;

import java.net.URL;

@ApplicationScoped
public class LedgerService implements LedgerServiceSpec {

    String fileName = "LedgerReport";

    String reportName = "Ledger";

    @Inject
    TechExcelServiceSpec techExcelService;

    @Inject
    LedgerRepository ledgerRepository;

    @Inject
    EmailService emailService;

    @Inject
    PrepareResponse prepareResponse;

    @ConfigProperty(name = "enable.test.configuration", defaultValue = "false")
    boolean enableTestConfiguration;

    @ConfigProperty(name = "testConfiguration.emailAddress", defaultValue = "")
    String testConfigEmail;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Override
    public RestResponse<GenericResponse> getLedgers(LedgerReqModel request) {

        LedgerReportOutput ledgerReportOutput = new LedgerReportOutput();
        try {
            LedgerReportDetails ledgerReportDetails = techExcelService.fetchLedgerDataFromTechExcel(request.getFromDate(), request.getToDate(), request.getClientCode(), request.getSegment(), null);

            if (ledgerReportDetails != null && ledgerReportDetails.getListLedgerReport() != null && !ledgerReportDetails.getListLedgerReport().isEmpty()) {

                List<TechExcelLedgerReportData> sourceList =
                        ledgerReportDetails.getListLedgerReport();

                BigDecimal deposit = sourceList.stream()
                        .filter(x -> "r".equalsIgnoreCase(x.getTransType()))
                        .map(TechExcelLedgerReportData::getCredit)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal withdraw = sourceList.stream()
                        .filter(x -> "p".equalsIgnoreCase(x.getTransType()))
                        .map(TechExcelLedgerReportData::getDebit)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal bills = sourceList.stream()
                        .filter(x -> "sj".equalsIgnoreCase(x.getTransType()))
                        .map(x -> x.getDebit().add(x.getCredit()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal others = sourceList.stream()
                        .filter(x -> "j".equalsIgnoreCase(x.getTransType()))
                        .map(TechExcelLedgerReportData::getDebit)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                List<LedgerReportData> ledgerReportList =
                        sourceList.stream()
                                .map(x -> {
                                    LedgerReportData d = new LedgerReportData();
                                    d.setExchange(x.getExchange());
                                    d.setDebit(LedgerUtility.convertToIndianCurrencyWithoutSymbol(x.getDebit()));
                                    d.setCredit(LedgerUtility.convertToIndianCurrencyWithoutSymbol(x.getCredit()));
                                    d.setNarration(x.getNarration());
                                    d.setVoucherDate(x.getVoucherDt());
                                    d.setVoucherDatestr(LedgerUtility.convertToDateFormat(x.getVoucherDt()));
                                    d.setBalance(LedgerUtility.convertToIndianCurrencyWithoutSymbol(x.getBalance()));
                                    d.setTransType(x.getTransType());
                                    d.setBillDownloadAllowed(x.isBillDownloadAllowed());
                                    d.setEntryDateTime(
                                            x.getEntryDateTime() != null
                                                    ? x.getEntryDateTime()
                                                    : LocalDateTime.MIN
                                    );
                                    return d;
                                })
                                .collect(Collectors.toList());

                ledgerReportOutput.setDeposit(LedgerUtility.convertToIndianCurrency(deposit));
                ledgerReportOutput.setWithdraw(LedgerUtility.convertToIndianCurrency(withdraw));
                ledgerReportOutput.setBills(LedgerUtility.convertToIndianCurrency(bills));
                ledgerReportOutput.setOthers(LedgerUtility.convertToIndianCurrency(others));

                ledgerReportOutput.setReportDate(
                        LedgerUtility.convertToDateFormat(request.getFromDate())
                                + " - " +
                                LedgerUtility.convertToDateFormat(request.getToDate())
                );

                ledgerReportOutput.setVirtualBlock(LedgerUtility.convertToIndianCurrency(techExcelService.fetchVirtualBlockTechExcel(
                        request.getClientCode(),
                        request.getFromDate(),
                        request.getToDate()
                )));

                ledgerReportOutput.setListLedgerReport(ledgerReportList);

                return prepareResponse.prepareSuccessResponseObject(ledgerReportOutput);

            } else {
                return prepareResponse.prepareFailedResponse(AppConstants.REST_NO_DATA);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            Log.error("Exception occurred while fetching Ledger details : " , ex);
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        }
    }

    @Override
    public byte[] downloadExcelLedgerReport(LedgerReqModel request) {

        GenericResponse response = new GenericResponse();
        byte[] fileStream = null;
        try {
            ReportDetails reportDetails  = fetchUserReportDetails(request);

            fileStream = generateExcelForLedgerReport(request, reportDetails);
        } catch (Exception e) {
            e.printStackTrace();
            Log.error("Exception while generating pdf ", e);
            throw new RuntimeException(e);
        }

        if (fileStream != null) {
            FileOutput fileOutput = new FileOutput(
                    fileStream,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
//                    fileName
                    "LedgerReport.xls"
            );
            response.setResult(fileOutput);
            response.setStatus(AppConstants.STATUS_OK);
            response.setMessage(AppConstants.SUCCESS_STATUS);
//            return RestResponse.ResponseBuilder.create(Response.Status.OK, response).build();
//            response.setData(fileOutput);
//            response.setSuccess(true);
//            response.setToastMessage(
//                    new ToastMessage(
//                            ApplicationMessages.DOWNLOAD_SUCCESS
//                                    .replace("{{ReportName}}", reportName),
//                            MessageType.SUCCESS
//                    )
//            );
            return fileStream;
        } else {
//            response.setSuccess(false);
//            response.setToastMessage(
//                    new ToastMessage(
//                            ApplicationMessages.SOMETHING_WENT_WRONG,
//                            MessageType.ERROR
//                    )
//            );
        }

        return null;
    }

    @Override
    public RestResponse<GenericResponse> mailExcelLedgerReport(LedgerReqModel request) {

        GenericResponse response = new GenericResponse();
        byte[] fileStream = null;
        UserDetailsForReportV1Result clientDetails = ledgerRepository.fetchUserDetails(request.getClientCode());
        try {
            ReportDetails reportDetails  = fetchUserReportDetails(request);

            fileStream = generateExcelForLedgerReport(request, reportDetails);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

        if(fileStream != null){
            String mailBody = ledgerReportMail(
                    clientDetails.getClientName(),
                    clientDetails.getClientCode(),
                    LedgerUtility.convertToDateFormat(
                            request.getFromDate().atStartOfDay()),
                    LedgerUtility.convertToDateFormat(
                            request.getToDate().atStartOfDay())
            );
            if (enableTestConfiguration) {
                clientDetails.setEmail(testConfigEmail);
            }

            boolean isMailSent = emailSend(
                    clientDetails.getEmail(),
                    "Ledger Report For " + request.getClientCode().toUpperCase(),
                    mailBody,
                    fileStream,
                    fileName,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            );
            if(isMailSent){
//                return prepareResponse.prepareSuccessResponseObject(fileStream);
                return prepareResponse.prepareSuccessResponseObject("Success");
            } else {
                return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
            }
        }
        return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
    }

    @Override
    public byte[] downloadPDFLedgerReport(LedgerReqModel request) {

        try {
            ReportDetails reportDetails  = fetchUserReportDetails(request);
            return generatePDFForLedgerReport(request,  reportDetails);
        } catch (Exception e) {
            e.printStackTrace();
            Log.error("Exception occurred while generating pdf ", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public RestResponse<GenericResponse> mailPDFLedgerReport(LedgerReqModel request) {

        try {
            ReportDetails reportDetails  = fetchUserReportDetails(request);
            byte[] pdfBytes = generatePDFForLedgerReport(request,  reportDetails);
            if(pdfBytes != null) {
                String mailBody = ledgerReportMail(
                        reportDetails.getClientName(),
                        reportDetails.getClientCode(),
                        LedgerUtility.convertToDateFormat(
                                request.getFromDate().atStartOfDay()),
                        LedgerUtility.convertToDateFormat(
                                request.getToDate().atStartOfDay())
                );
                if (enableTestConfiguration) {
                    reportDetails.setEmail(testConfigEmail);
                }
                boolean isMailSent = emailSend(
                        reportDetails.getEmail(),
                        "Ledger Report For " + request.getClientCode().toUpperCase(),
                        mailBody,
                        pdfBytes,
                        fileName,
                        "application/pdf"
                );
                if(isMailSent){
                    return prepareResponse.prepareSuccessResponseObject(AppConstants.SUCCESS_STATUS);
                } else {
                    return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.error("Exception occurred : ", e);
            System.out.println("Exception occurred. "+e.getMessage());
        }
        return prepareResponse.prepareFailedResponse("No data available to generate report");
    }

    @Override
    public Response downloadPDFContractBillsReport(LedgerReqModel request) {
        FileOutput file = null;
        try {
            file = fetchContractBillsFromTechExcel(request.getFromDate(), request.getToDate(), request.getClientCode(), false);
            if(file == null){
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("Error")
                        .build();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.error("Exception occurred : ", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error")
                    .build();
        }
//        return Response.ok(AppConstants.SUCCESS_STATUS)
        return Response.ok(file.getFile())
                .type("application/pdf")
                .header(
                        "Content-Disposition",
                        "attachment; filename=\""+file.getFileName()+"\""
                )
                .build();
    }

    @Override
    public RestResponse<GenericResponse> mailPDFContractBillsReport(LedgerReqModel request) {
        try {
            FileOutput file = fetchContractBillsFromTechExcel(request.getFromDate(), request.getToDate(), request.getClientCode(), false);
            ReportDetails reportDetails  = fetchUserReportDetails(request);
            if(file.getFile() != null) {
                String mailBody = contractBillMail(
                        reportDetails.getClientName(),
                        reportDetails.getClientCode(),
                        LedgerUtility.convertToDateFormat(
                                request.getFromDate().atStartOfDay()),
                        LedgerUtility.convertToDateFormat(
                                request.getToDate().atStartOfDay())
                );
                if (enableTestConfiguration) {
                    reportDetails.setEmail(testConfigEmail);
                }
                boolean isMailSent = emailSend(
                        reportDetails.getEmail(),
                        "Contract Bills Report For " + request.getClientCode().toUpperCase(),
                        mailBody,
                        file.getFile(),
                        fileName,
                        "application/pdf"
                );
                if(isMailSent){
                    return prepareResponse.prepareSuccessResponseObject(AppConstants.SUCCESS_STATUS);
                } else {
                    return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            Log.error("Exception occurred : ", e);
            throw new RuntimeException(e);
        }
        return prepareResponse.prepareSuccessResponseObject("Success");
    }

    @Override
    public RestResponse<GenericResponse> listReportSegmentsForClient(ClientCodeInput request) {

        List<ReportSegmentsForClient> segmentsForClients = null;
        try {
            segmentsForClients = ledgerRepository.fetchReportSegmentsForClient(request.getClientCode());
            return prepareResponse.prepareSuccessResponseObject(segmentsForClients);
        } catch (Exception e) {
            Log.error("Exception occurred while fetching report segments for client. ", e);
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        }
    }

    @Override
    public RestResponse<GenericResponse> listFinancialYearsForReport() {

        List<FinancialYearsForReport> financialYearsList = null;
        try {
            financialYearsList = ledgerRepository.fetchFinancialYearsForReport();
            return prepareResponse.prepareSuccessResponseObject(financialYearsList);
        } catch (Exception e) {
            Log.error("Exception occurred while fetching Financial Years. ", e);
            return prepareResponse.prepareFailedResponse(AppConstants.FAILED_STATUS);
        }
    }

    private boolean emailSend(String toMail, String clientCode, String mailBody, byte[] fileData, String fileName, String fileFormat){
        boolean isMailSent = emailService.emailSend(
                toMail,
                "Ledger Report For " + clientCode,
                mailBody,
                fileData,
                fileName,
                fileFormat
        );
        return isMailSent;
    }

    public FileOutput fetchContractBillsFromTechExcel(
            LocalDate fromDate,
            LocalDate toDate,
            String clientCode,
            boolean isBillDownload
    ) {

        GenericResponse response = new GenericResponse();

        try {
            // Fetch API details (replace with actual DB call)
            TechExcelApiDetailsV1Result api =
                    ledgerRepository.getTechExcelApiDetails("ContractBills", fromDate, toDate);

            if (api == null) {
//                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
//                        .entity("Something went wrong")
//                        .build();
                Log.error("Could not get details of tech excel from database. ");
                throw new RuntimeException("Could not get details of tech excel from database.");
            }

            // Build URL
            String url = api.getHost() + ":" + api.getPort() + "/"
                    + api.getBaseapi() + "/" + api.getBaseurl();

            url = url
                    .replace("#UrlUserName", api.getUserName())
                    .replace("#UrlPassword", api.getPassword())
                    .replace("#UrlDatabase", api.getDataBaseName())
                    .replace("#UrlDataYear", String.valueOf(api.getFinancialYear()))
                    .replace("#FROMDATE", fromDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    .replace("#TODATE", toDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                    .replace("#Client_Id", clientCode);

            // Call TechExcel API
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> httpResponse =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() != 200 || httpResponse.body().isBlank()) {
//                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
//                        .entity("Something went wrong")
//                        .build();
                Log.error("TechExcel api did not returned proper response. ");
                throw new RuntimeException("TechExcel api did not returned proper response");
            }

            String result = httpResponse.body();

            // Convert response → List
            List<TechExcelContractNoteReportData> list = TechExcelJsonParser.parseTechExcelContractNote(result);

            // Group & process dates
            list = list.stream()
                    .collect(Collectors.groupingBy(
                            x -> x.getPath().toLowerCase(),
                            Collectors.collectingAndThen(
                                    Collectors.maxBy(Comparator.comparing(TechExcelContractNoteReportData::getGenerateDateStr)),
                                    Optional::get
                            )
                    ))
                    .values()
                    .stream()
                    .collect(Collectors.toList());

            for (TechExcelContractNoteReportData x : list) {
                if (x.getGenerateDateStr() != null) {
                    x.setGenerateDate(
                            LocalDate.parse(x.getGenerateDateStr(), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    );
                }
                if (x.getDocDateStr() != null) {
                    x.setDocDate(
                            LocalDate.parse(x.getDocDateStr(), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    );
                }
            }

            // Filter by date
            if (isBillDownload) {
                list = list.stream()
                        .filter(x -> x.getDocDate().equals(fromDate))
                        .collect(Collectors.toList());
            } else {
                list = list.stream()
                        .filter(x ->
                                !x.getDocDate().isBefore(fromDate) &&
                                        !x.getDocDate().isAfter(toDate)
                        )
                        .collect(Collectors.toList());
            }

            // File path
            Path basePath = Paths.get(
                    System.getProperty("user.dir"),
                    "wwwroot", "ContractNote", clientCode
            );

            Files.createDirectories(basePath);
            cleanDirectory(basePath);

            // Download files
            if (list.size() == 1) {
                return handleSingleFile(list.get(0));
            } else if (list.size() > 1) {
                return handleMultipleFiles(list, basePath, api, clientCode);
            } else {
//                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
//                        .entity("File not found")
//                        .build();
                Log.error("File not found");
                throw new RuntimeException("File not found");
            }
        } catch (Exception e) {
            Log.error("TechExcel error : ", e);
            e.printStackTrace();
//            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
//                    .entity("Something went wrong")
//                    .build();
            Log.error("Something went wrong");
            throw new RuntimeException("Something went wrong");
        }
    }

    public FileOutput handleSingleFile(TechExcelContractNoteReportData item) {
        try {
            // 1. Build HTTP request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(item.getPath()))
                    .GET()
                    .build();

            Log.info("Path : " + item.getPath());

            // 2. Send request
            HttpResponse<InputStream> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());

            // 3. Validate response
            if (response.statusCode() != 200) {
                Log.error("Failed to download PDF. ");
//                return Response.status(Response.Status.BAD_GATEWAY)
//                        .entity("Unable to download PDF")
//                        .build();
                throw new RuntimeException("Unable to download PDF.");
            }

            // 4. Read stream into byte[]
            byte[] pdfBytes;
            try (InputStream is = response.body()) {
                pdfBytes = is.readAllBytes();
            }

            // 5. Extract filename correctly from URL query param
            String fileName = item.getDocDate().format(DateTimeFormatter.ofPattern("dd_MM_yyyy"))
                    + "_" + extractFileNameFromUrl(item.getPath());

            // 6. Return PDF response
//            return Response.ok(pdfBytes)
//            return Response.ok("Success")
//                    .type("application/pdf")
//                    .header("Content-Disposition",
//                            "attachment; filename=\"" + fileName + "\"")
//                    .build();

            return new FileOutput(pdfBytes, "application/pdf", fileName);
        } catch (Exception e) {
            Log.error("Error while downloading PDF", e);
//            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
//                    .entity("Internal server error")
//                    .build();
            throw new RuntimeException("Error while downloading PDF ", e);
        }
    }

    private FileOutput handleMultipleFiles(
            List<TechExcelContractNoteReportData> list,
            Path basePath,
            TechExcelApiDetailsV1Result api,
            String clientCode
    ) throws Exception {

        for (TechExcelContractNoteReportData item : list) {

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(item.getPath()))
                    .GET()
                    .build();

            HttpResponse<InputStream> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to download file: " + item.getPath());
            }

            String originalFileName = extractFileNameFromUrl(item.getPath());

            String fileName =
                    item.getDocDate().format(DateTimeFormatter.ofPattern("dd_MM_yyyy"))
                            + "_" + originalFileName;

            Path targetFile = basePath.resolve(fileName);

            try (InputStream in = response.body()) {
                Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }

        String zipName =
                "ContractBills_" + api.getFyText() + "_" + clientCode.toUpperCase() + ".zip";
        Path zipPath = basePath.getParent().resolve(zipName);
        zipDirectory(basePath, zipPath);

        byte[] zipBytes = Files.readAllBytes(zipPath);

//        return Response.ok("Success")
//                .header("Content-Type", "application/zip")
//                .header("Content-Disposition",
//                        "attachment; filename=\"" + zipName + "\"")
//                .build();
        return new FileOutput(zipBytes, "application/zip", zipName);
    }

    private static String extractFileNameFromUrl(String url) {
        URI uri = URI.create(url);
        String query = uri.getQuery(); // FileName=13062025/CN_WA5320_Grp1_383151.PDF

        if (query == null) {
            throw new IllegalArgumentException("No query params in URL: " + url);
        }

        for (String param : query.split("&")) {
            String[] pair = param.split("=", 2);
            if (pair.length == 2 && pair[0].equalsIgnoreCase("FileName")) {
                String fullPath = pair[1];
                return fullPath.substring(fullPath.lastIndexOf('/') + 1);
            }
        }

        throw new IllegalArgumentException("FileName param not found in URL: " + url);
    }

    private void cleanDirectory(Path directory) throws IOException {

        if (directory == null || !Files.exists(directory) || !Files.isDirectory(directory)) {
            return;
        }

        try (Stream<Path> paths = Files.list(directory)) {
            paths.forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        }
    }

    private void zipDirectory(Path sourceDir, Path zipFile) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile))) {
            Files.walk(sourceDir)
                    .filter(path -> !Files.isDirectory(path))
                    .filter(path -> !path.equals(zipFile))
                    .forEach(path -> {
                        try {
                            zos.putNextEntry(new ZipEntry(sourceDir.relativize(path).toString()));
                            Files.copy(path, zos);
                            zos.closeEntry();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        }
    }

    private ReportDetails fetchUserReportDetails(LedgerReqModel request) {
        UserDetailsForReportV1Result clientDetails = ledgerRepository.fetchUserDetails(request.getClientCode());

        ReportDetails reportDetails = new ReportDetails();
        reportDetails.setClientCode(clientDetails.getClientCode());
        reportDetails.setClientName(clientDetails.getClientName());
        reportDetails.setSubBrokerCode(clientDetails.getSubBrokerCode());
        reportDetails.setRmCode(clientDetails.getRmCode());
        reportDetails.setBranchCode(clientDetails.getBranchCode());
        reportDetails.setReportName(reportName);
        reportDetails.setSegment(request.getSegment());
        reportDetails.setYear(request.getFromDate().getYear() + " - " + request.getToDate().getYear());
        reportDetails.setFromAndToDate(
                LedgerUtility.convertToDateFormat(request.getFromDate
                        ().atStartOfDay()) +
                        " - " +
                        LedgerUtility.convertToDateFormat(request.getToDate().atStartOfDay())
        );
        reportDetails.setReportAsOnDate(
                LedgerUtility.convertToDateTimeFormat(LocalDateTime.now())
        );
        return reportDetails;
    }

    public byte[] generatePDFForLedgerReport(
            LedgerReqModel request,
            ReportDetails reportDetails
    ) {
        try {
            LedgerReportDetails ledgerReportDetails =
                    techExcelService.fetchLedgerDataFromTechExcel(
                            request.getFromDate(),
                            request.getToDate(),
                            request.getClientCode(),
                            request.getSegment(),
                            "pdf"
                    );

            if (request.getFilter() != null && !request.getFilter().isEmpty()) {

                String filterString =
                        request.getFilter().substring(0, request.getFilter().length() - 1);
                String[] filters = filterString.split(",");
                Map<String, List<String>> groupedFilters =
                        Arrays.stream(filters)
                                .collect(Collectors.groupingBy(Function.identity()));
                for (String key : groupedFilters.keySet()) {
                    String filter;
                    switch (key) {
                        case "deposit":
                            filter = "r";
                            break;
                        case "withdraw":
                            filter = "p";
                            break;
                        case "bills":
                            filter = "sj";
                            break;
                        case "others":
                            filter = "j";
                            break;
                        default:
                            filter = "";
                            break;
                    }

                    String finalFilter = filter;
                    ledgerReportDetails.setListLedgerReport(
                            ledgerReportDetails.getListLedgerReport()
                                    .stream()
                                    .filter(x ->
                                            !x.getTransType()
                                                    .toLowerCase()
                                                    .equals(finalFilter))
                                    .collect(Collectors.toList())
                    );
                }
            }

            List<LedgerReportData> listLedgerReportDetails =
                    ledgerReportDetails.getListLedgerReport()
                            .stream()
                            .map(x -> {
                                LedgerReportData data = new LedgerReportData();
                                data.setExchange(x.getExchange());
                                data.setDebit(LedgerUtility.convertToIndianCurrencyWithoutSymbol(
                                        x.getDebit()));
                                data.setCredit(LedgerUtility.convertToIndianCurrencyWithoutSymbol(
                                        x.getCredit()));
                                data.setNarration(x.getNarration());
                                data.setVoucherDatestr(LedgerUtility.convertToDateFormat(
                                        x.getVoucherDt()));
                                data.setBalance(LedgerUtility.convertToIndianCurrencyWithoutSymbol(
                                        x.getBalance()));
                                data.setTransType(x.getTransType());
                                return data;
                            })
                            .collect(Collectors.toList());

            try {
                Map<String, Object> params = new HashMap<>();
                params.put("LedgerDetailsParam", new JRBeanCollectionDataSource(listLedgerReportDetails));

                Map<String, Object> clientMap = new HashMap<>();
                clientMap.put("clientCode", reportDetails.getClientCode());
                clientMap.put("clientName", reportDetails.getClientName());
                clientMap.put("address", reportDetails.getAddress());
                clientMap.put("branchCode", reportDetails.getBranchCode());
                clientMap.put("familyGroup", reportDetails.getFamilyGroup());
                clientMap.put("email", reportDetails.getEmail());
                clientMap.put("mobile", reportDetails.getClientMobileNo());

                params.put("ClientDetailsParam", clientMap);

                InputStream jrxml = Thread.currentThread()
                        .getContextClassLoader()
                        .getResourceAsStream("reports/LedgerReport.jrxml");

                if (jrxml == null) {
                    throw new RuntimeException("JRXML not found");
                }

                JasperDesign design = JRXmlLoader.load(jrxml);
                JasperReport report = JasperCompileManager.compileReport(design);

                JasperPrint print = JasperFillManager.fillReport(
                        report,
                        params,
                        new JREmptyDataSource()
                );
                return JasperExportManager.exportReportToPdf(print);
            } catch (Exception e) {
                Log.error("PDF generation failed : ", e);
                throw new RuntimeException("PDF generation failed", e);
            }

        } catch (Exception ex) {
            Log.error("PDF generation failed : ", ex);
            throw new RuntimeException("PDF generation failed", ex);
        }
    }

    private String contractBillMail(String fullName,
                                    String clientCode,
                                    String fromDate,
                                    String toDate) throws IOException {

        if (fullName == null){
            fullName = "";
        }
        fullName = toTitleCase(fullName.toLowerCase(Locale.getDefault()))
                .replace("_", "");
        String mailBody = readHtmlTemplate(
                "mailFormat/ContractBillMail.html"
        );

        return mailBody
                .replace("{{Client Name}}", fullName)
                .replace("{{Client Code}}", clientCode)
                .replace("{{FROM date}}", fromDate)
                .replace("{{TO date}}", toDate);
    }


    private String ledgerReportMail(
            String fullName,
            String clientCode,
            String fromDate,
            String toDate
    ) {
        if (fullName == null){
            fullName = "";
        }
        fullName = toTitleCase(fullName.toLowerCase(Locale.getDefault()))
                .replace("_", "");

        String mailBody = readHtmlTemplate(
                "mailFormat/LedgerReportMail.html"
        );

        return mailBody
                .replace("{{ClientName}}", fullName)
                .replace("{{ClientCode}}", clientCode == null ? "" : clientCode)
                .replace("{{FromDate}}", fromDate == null ? "" : fromDate)
                .replace("{{ToDate}}", toDate == null ? "" : toDate);
    }

    private String readHtmlTemplate(String filePath) {
//        try {
//            return Files.readString(
//                    Path.of(filePath),
//                    StandardCharsets.UTF_8
//            );
//        } catch (IOException ex) {
//            Log.error("Error occurred : ", ex);
//            System.out.println("Unable to read template : "+ex.getMessage());
//            throw new RuntimeException(
//                    "Unable to read mail template: " + filePath, ex
//            );
//        }

        try (InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(filePath)) {

            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            Log.error("Error occurred : ", e);
            System.out.println("Unable to read template : "+e.getMessage());
            throw new RuntimeException(
                    "Unable to read mail template: " + filePath, e
            );
        }
    }

    /**
     * Convert input to Title Case preserving non-letter tokens (spaces, punctuation).
     * This implementation is defensive against empty segments and null input.
     */
    private String toTitleCase(String input) {
        if (input == null || input.isEmpty()) {
            return input == null ? "" : input;
        }

        input = input.trim();
        StringBuilder titleCase = new StringBuilder(input.length());
        BreakIterator wordIterator = BreakIterator.getWordInstance(Locale.getDefault());
        wordIterator.setText(input);

        int start = wordIterator.first();
        for (int end = wordIterator.next();
             end != BreakIterator.DONE;
             start = end, end = wordIterator.next()) {

            if (start >= end) continue; // defensive

            String word = input.substring(start, end);
            if (word.isEmpty()) continue;

            // If the token starts with a letter/digit, capitalize first character.
            // Otherwise (spaces, punctuation) append as-is.
            char firstChar = word.charAt(0);
            if (Character.isLetterOrDigit(firstChar)) {
                titleCase.append(Character.toUpperCase(firstChar));
                if (word.length() > 1) {
                    titleCase.append(word.substring(1));
                }
            } else {
                titleCase.append(word);
            }
        }
        return titleCase.toString();
    }

    private byte[] generateExcelForLedgerReport(LedgerReqModel request,
                                                ReportDetails reportDetails) throws Exception {
        try {
            LedgerReportDetails ledger =
                    techExcelService.fetchLedgerDataFromTechExcel(
                            request.getFromDate(),
                            request.getToDate(),
                            request.getClientCode(),
                            request.getSegment(),
                            "xlsx"
                    );

            // ---------- FILTER ----------
            if (request.getFilter() != null && !request.getFilter().isBlank()) {
                String[] filters = request.getFilter()
                        .substring(0, request.getFilter().length() - 1)
                        .split(",");

                Set<String> excludeTypes = Arrays.stream(filters)
                        .map(f -> {
                            switch (f) {
                                case "deposit":
                                    return "r";
                                case "withdraw":
                                    return "p";
                                case "bills":
                                    return "sj";
                                case "others":
                                    return "j";
                                default:
                                    return "";
                            }
                        })
                        .collect(Collectors.toSet());

                ledger.setListLedgerReport(
                        ledger.getListLedgerReport().stream()
                                .filter(x -> !excludeTypes.contains(x.getTransType().toLowerCase()))
                                .collect(Collectors.toList())
                );
            }

            reportDetails.setYear(ledger.getFyFullText());

            return generateLedgerExcelReport(reportDetails, ledger.getListLedgerReport(),"/resources/imagaes/Jainam.jpg");

        } catch (Exception ex) {
            ex.printStackTrace();
            Log.error("Error generating ledger excel : ", ex);
            throw ex;
        }
    }

    public static byte[] generateLedgerExcelReport(
            ReportDetails details,
            List<TechExcelLedgerReportData> rows,
            String reportLogoUrl
    ) {
        reportLogoUrl = null;
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet(details.getReportName());

            /* ---------------- Styles ---------------- */

            CellStyle headerStyle = workbook.createCellStyle();
            Font boldFont = workbook.createFont();
            boldFont.setBold(true);
            headerStyle.setFont(boldFont);
            headerStyle.setBorderTop(BorderStyle.THIN);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            headerStyle.setBorderLeft(BorderStyle.THIN);
            headerStyle.setBorderRight(BorderStyle.THIN);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);

            CellStyle leftStyle = workbook.createCellStyle();
            leftStyle.setAlignment(HorizontalAlignment.LEFT);
            setBorders(leftStyle);

            CellStyle rightStyle = workbook.createCellStyle();
            rightStyle.setAlignment(HorizontalAlignment.RIGHT);
            setBorders(rightStyle);

            /* ---------------- Logo ---------------- */

            if (reportLogoUrl != null && !reportLogoUrl.isBlank()) {
                try (InputStream logoStream = new URL(reportLogoUrl).openStream()) {
                    byte[] imageBytes = IOUtils.toByteArray(logoStream);
                    int pictureIdx = workbook.addPicture(imageBytes, Workbook.PICTURE_TYPE_PNG);
                    CreationHelper helper = workbook.getCreationHelper();
                    Drawing<?> drawing = sheet.createDrawingPatriarch();
                    ClientAnchor anchor = helper.createClientAnchor();
                    anchor.setCol1(0);
                    anchor.setRow1(0);
                    drawing.createPicture(anchor, pictureIdx).resize();
                }
            }

            /* ---------------- Report Header ---------------- */

            createKeyValueRow(sheet, 0, "Client Code", details.getClientCode(), "Report Name", details.getReportName());
            createKeyValueRow(sheet, 1, "Client Name", details.getClientName(), "Segment", details.getSegment());
            createKeyValueRow(sheet, 2, "Sub Broker Code", details.getSubBrokerCode(), "Year", details.getYear());
            createKeyValueRow(sheet, 3, "RM Code", details.getRmCode(), "From - To Date", details.getFromAndToDate());
            createKeyValueRow(sheet, 4, "Branch Code", details.getBranchCode(), "Report As On", details.getReportAsOnDate());

            /* ---------------- Table Header ---------------- */

            int headerRowIndex = 6;
            Row headerRow = sheet.createRow(headerRowIndex);

            String[] headers = {
                    "Date",
                    "Exchange",
                    "Narration",
                    "Debit (₹)",
                    "Credit (₹)",
                    "Balance (₹)"
            };

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            /* ---------------- Table Data ---------------- */

            int rowIndex = headerRowIndex + 1;

            if (rows != null && !rows.isEmpty()) {
                for (TechExcelLedgerReportData data : rows) {
                    Row row = sheet.createRow(rowIndex++);

                    createCell(row, 0, data.getVoucherDate(), leftStyle);
                    createCell(row, 1, data.getExchange(), leftStyle);
                    createCell(row, 2, data.getNarration(), leftStyle);
                    createCell(row, 3, String.valueOf(data.getDebit()), rightStyle);
                    createCell(row, 4, String.valueOf(data.getCredit()), rightStyle);
                    createCell(row, 5, String.valueOf(data.getBalance()), rightStyle);
                }
            } else {
                Row row = sheet.createRow(rowIndex);
                Cell cell = row.createCell(0);
                cell.setCellValue("No record found");
                cell.setCellStyle(headerStyle);
                sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(
                        rowIndex, rowIndex, 0, headers.length - 1
                ));
            }

            /* ---------------- Auto Size ---------------- */

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(out);
            return out.toByteArray();

        } catch (Exception e) {
            Log.error("Failed to generate Excel report : ", e);
            throw new RuntimeException("Failed to generate Excel report", e);
        }
    }

    private static void setBorders(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private static void createCell(Row row, int col, String value, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(value != null ? value : "");
        cell.setCellStyle(style);
    }

    private static void createKeyValueRow(
            Sheet sheet,
            int rowIndex,
            String key1,
            String value1,
            String key2,
            String value2
    ) {
        Row row = sheet.createRow(rowIndex);

        row.createCell(3).setCellValue(key1);
        row.createCell(4).setCellValue(value1);
        row.createCell(5).setCellValue(key2);
        row.createCell(6).setCellValue(value2);
    }
}
