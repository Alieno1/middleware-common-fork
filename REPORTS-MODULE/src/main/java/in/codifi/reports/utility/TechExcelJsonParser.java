package in.codifi.reports.utility;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.codifi.reports.model.TechExcelContractNoteReportData;
import in.codifi.reports.model.TechExcelLedgerReportData;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TechExcelJsonParser {

    private static final ObjectMapper mapper = new ObjectMapper();

//    public static List<TechExcelLedgerReportData> parse(String json) {
//        try {
//            return mapper.readValue(
//                    json,
//                    new TypeReference<List<TechExcelLedgerReportData>>() {}
//            );
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to parse TechExcel response", e);
//        }
//    }

    public static List<TechExcelLedgerReportData> parse(String json) throws Exception {

        JsonNode root = mapper.readTree(json);

        // Read columns
        List<String> columns = new ArrayList<>();
        root.get("COLUMNS").forEach(c -> columns.add(c.asText()));

        List<TechExcelLedgerReportData> result = new ArrayList<>();

        // Iterate rows
        for (JsonNode row : root.get("DATA")) {

            TechExcelLedgerReportData data = new TechExcelLedgerReportData();

            for (int i = 0; i < columns.size(); i++) {
                String column = columns.get(i);
                String value = row.get(i).asText("");

                switch (column) {
                    case "PUNCH_TIME":
                        data.setPunchTime(value);
                        break;

                    case "VOUCHERDATE":
                        data.setVoucherDate(value);
                        break;

                    case "COCD":
                        data.setCocd(value);
                        data.setExchange(value);
                        break;

                    case "NARRATION":
                        data.setNarration(value);
                        break;

                    case "DR_AMT":
                        data.setDrAmt(value);
                        break;

                    case "CR_AMT":
                        data.setCrAmt(value);
                        break;

                    case "TRANS_TYPE":
                        data.setTransType(value);
                        data.setBillDownloadAllowed("sj".equalsIgnoreCase(value));
                        break;

                    case "BILLNO":
                        data.setBillNo(value);
                        break;

                    default:
                        // optional: handle unknown columns
                        break;
                }

            }

            // ---------- Derived fields ----------
            BigDecimal debit = LedgerUtility.parseDecimal(data.getDrAmt());
            BigDecimal credit = LedgerUtility.parseDecimal(data.getCrAmt());

            data.setDebit(debit);
            data.setCredit(credit);

            if (!data.getPunchTime().isBlank()) {
                data.setEntryDateTime(LedgerUtility.parseDateTime(data.getPunchTime()));
            }

            if (!data.getVoucherDate().isBlank()) {
                data.setVoucherDt(LedgerUtility.parseDateTime(data.getVoucherDate()));
            }

            // Filter like .NET code
            if (credit.compareTo(BigDecimal.ZERO) != 0 ||
                    debit.compareTo(BigDecimal.ZERO) != 0) {
                result.add(data);
            }
        }

        // Sort by entry time
        result.sort(Comparator.comparing(
                TechExcelLedgerReportData::getEntryDateTime,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));

        return result;
    }

    public static List<TechExcelContractNoteReportData> parseTechExcelContractNote(String json) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(json);

            // Read column names
            List<String> columns = new ArrayList<>();
            root.get("COLUMNS").forEach(c -> columns.add(c.asText()));

            // Find required indexes
            int pathIdx = columns.indexOf("PATH");
            int genDateIdx = columns.indexOf("GENERATEDATE");
            int docDateIdx = columns.indexOf("DOCDATE");

            List<TechExcelContractNoteReportData> result = new ArrayList<>();

            for (JsonNode row : root.get("DATA")) {
                TechExcelContractNoteReportData obj =
                        new TechExcelContractNoteReportData();

                obj.setPath(row.get(pathIdx).asText());
                obj.setGenerateDateStr(row.get(genDateIdx).asText());
                obj.setDocDateStr(row.get(docDateIdx).asText());

                // Parse dates safely
                obj.setGenerateDate(LedgerUtility.parseDate(obj.getGenerateDateStr()));
                obj.setDocDate(LedgerUtility.parseDate(obj.getDocDateStr()));

                result.add(obj);
            }

            return result;

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse TechExcel response", e);
        }
    }


}
