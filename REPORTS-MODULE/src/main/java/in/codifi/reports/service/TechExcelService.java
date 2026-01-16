package in.codifi.reports.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.codifi.reports.model.LedgerReportDetails;
import in.codifi.reports.model.TechExcelApiDetailsV1Result;
import in.codifi.reports.model.TechExcelLedgerReportData;
import in.codifi.reports.repository.LedgerRepository;
import in.codifi.reports.service.spec.TechExcelServiceSpec;
import in.codifi.reports.utility.LedgerUtility;
import in.codifi.reports.utility.TechExcelJsonParser;
import io.quarkus.logging.Log;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class TechExcelService implements TechExcelServiceSpec {

    @Inject
    LedgerRepository ledgerRepository;

    private static final String reportName = "Ledger";

    private static final String DATA_NOT_FOUND = "Data not found.";


    public BigDecimal fetchVirtualBlockTechExcel(String clientCode, LocalDate fromDate, LocalDate toDate) {
        BigDecimal virtualBlock = BigDecimal.ZERO;

        try {
            // Fetch API details using JDBC
            TechExcelApiDetailsV1Result techExcelApiDetailsResult = ledgerRepository.getTechExcelApiDetails("ClientBalance", fromDate, toDate);

            if (techExcelApiDetailsResult == null) {
                return BigDecimal.ZERO;
            }

//            Build TechExcel URL
            String techExcelURL = (techExcelApiDetailsResult.host + ":" + techExcelApiDetailsResult.port + "/" +
                    techExcelApiDetailsResult.baseapi + "/" + techExcelApiDetailsResult.baseurl.trim())
                    .replace("#UrlUserName", techExcelApiDetailsResult.userName)
                    .replace("#URLPASSWORD", techExcelApiDetailsResult.password)
                    .replace("#URLDATABASE", techExcelApiDetailsResult.dataBaseName)
                    .replace("#UrlDataYear", String.valueOf(techExcelApiDetailsResult.financialYear))
                    .replace("#Client_ID", clientCode);

            Log.info("Calling tech excel API : "+techExcelURL);
            //  HTTP call (Java 11+ client)
            HttpClient httpClient = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(techExcelURL))
                    .GET()
                    .build();

            LocalDateTime startTime = LocalDateTime.now();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            LocalDateTime endTime = LocalDateTime.now();

            Log.info("startTime : "+startTime.toString() +" , endTime : "+endTime.toString());
//            Log.info("Response : " + response.body());

            if (response.body() == null || response.body().isBlank()) {
                return BigDecimal.ZERO;
            }

            // Parse JSON
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(response.body());

            if (rootNode.isArray()) {
                for (JsonNode node : rootNode) {
                    String value = node.path("VirtualDB").asText("0");
                    virtualBlock = virtualBlock.add(new BigDecimal(value));
                }
            }

        } catch (Exception ex) {
            Log.error("Error while fetching virtual block from TechExcel - " + ex.getMessage());
            throw new RuntimeException(ex);
        }

        return virtualBlock;
    }

    public LedgerReportDetails fetchLedgerDataFromTechExcel(LocalDate fromDate, LocalDate toDate, String clientCode, String segment, String reportExtension) {

        LedgerReportDetails ledgerReportDetails = new LedgerReportDetails();

        try {
            TechExcelApiDetailsV1Result techExcelApiDetailsV1Result = ledgerRepository.getTechExcelApiDetails("LedgerReport", fromDate, toDate);

            if (techExcelApiDetailsV1Result == null) {
                ledgerReportDetails.setSuccess(false);
                ledgerReportDetails.setMessage(DATA_NOT_FOUND);
                return ledgerReportDetails;
            }

            ledgerReportDetails.setFyFullText(techExcelApiDetailsV1Result.fyFullText);
            String fileName = LedgerUtility.filename(
                    reportName,
                    techExcelApiDetailsV1Result.fyText,
                    clientCode.toUpperCase(),
                    reportExtension
            );

            // Build URL
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            String techExcelURL = (techExcelApiDetailsV1Result.host + ":" + techExcelApiDetailsV1Result.port + "/" +
                    techExcelApiDetailsV1Result.baseapi + "/" + techExcelApiDetailsV1Result.baseurl)
                    .replace("#UrlUserName", techExcelApiDetailsV1Result.userName)
                    .replace("#URLPASSWORD", techExcelApiDetailsV1Result.password)
                    .replace("#URLDATABASE", techExcelApiDetailsV1Result.dataBaseName)
                    .replace("#UrlDataYear", String.valueOf(techExcelApiDetailsV1Result.financialYear))
                    .replace("#FromDate", fromDate.format(formatter))
                    .replace("#ToDate", toDate.format(formatter))
                    .replace("#ClientCode", clientCode)
                    .replace("#COCDLIST", segment);

            // HTTP Call
            HttpClient httpClient = HttpClient.newHttpClient();
            LocalDateTime startTime = LocalDateTime.now();

            Log.info("Calling tech excel API - " + techExcelURL);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(techExcelURL))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            LocalDateTime endTime = LocalDateTime.now();

            Log.info("startTime : "+startTime.toString() +" , endTime : "+endTime.toString());
//            Log.info("startTime : {0} , endTime : {1} " , startTime.toString() , endTime.toString());
//            Log.info("Response : " + response.body());

            if (response.body() == null || response.body().isBlank()) {
                ledgerReportDetails.setSuccess(false);
                ledgerReportDetails.setMessage(DATA_NOT_FOUND);
                return ledgerReportDetails;
            }

            List<TechExcelLedgerReportData> ledgerList =
                    TechExcelJsonParser.parse(response.body());

            List<TechExcelLedgerReportData> filteredList =
                    ledgerList.stream()
                            .filter(x ->
                                    (x.getCrAmt() != null && !x.getCrAmt().isBlank() && new BigDecimal(x.getCrAmt()).compareTo(BigDecimal.ZERO) != 0)
                                            ||
                                            (x.getDrAmt() != null && !x.getDrAmt().isBlank() && new BigDecimal(x.getDrAmt()).compareTo(BigDecimal.ZERO) != 0)
                            )
                            .sorted(Comparator.comparing(
                                    x -> LedgerUtility.parseDateTimeSafe(x.getPunchTime()),
                                    Comparator.nullsFirst(Comparator.naturalOrder())
                            ))
                            .collect(Collectors.toList());


            BigDecimal runningBalance = BigDecimal.ZERO;

            for (TechExcelLedgerReportData x : filteredList) {

                x.setExchange(x.getCocd());
                x.setEntryDateTime(LedgerUtility.parseDateTimeSafe(x.getPunchTime()));
                x.setVoucherDt(LedgerUtility.parseDateTimeSafe(x.getVoucherDate()));

                x.setDebit(LedgerUtility.parseDecimalSafe(x.getDrAmt()));
                x.setCredit(LedgerUtility.parseDecimalSafe(x.getCrAmt()));

                if ("OPENING BALANCE".equalsIgnoreCase(x.getNarration())) {
                    x.setVoucherDt(fromDate.atStartOfDay());
                }

                x.setTransType(x.getTransType() != null ? x.getTransType().trim() : "");
                x.setBillDownloadAllowed("sj".equalsIgnoreCase(x.getTransType()));

                runningBalance = runningBalance.add(x.getCredit()).subtract(x.getDebit());
                x.setBalance(runningBalance);
            }

            ledgerReportDetails.setListLedgerReport(
                    filteredList.stream()
                            .sorted(Comparator.comparing(
                                    TechExcelLedgerReportData::getEntryDateTime,
                                    Comparator.nullsLast(Comparator.reverseOrder())
                            ))
                            .collect(Collectors.toList())
            );

            ledgerReportDetails.setSuccess(true);

        } catch (Exception ex) {
            ledgerReportDetails.setSuccess(false);
            ledgerReportDetails.setMessage("Something went wrong");
            Log.error("Ledger fetch failed - " + ex.getMessage());
            throw new RuntimeException(ex);
        }
        return ledgerReportDetails;
    }

}
