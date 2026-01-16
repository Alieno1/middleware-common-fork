package in.codifi.reports.utility;

import io.quarkus.logging.Log;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class LedgerUtility {

    private static final DecimalFormat INDIAN_CURRENCY_FORMAT;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern(
            "MMMM, dd yyyy HH:mm:ss Z",
            Locale.ENGLISH
    );

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ENGLISH);
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');

        // Indian numbering format
        INDIAN_CURRENCY_FORMAT = new DecimalFormat("#,##,##0.00", symbols);
        INDIAN_CURRENCY_FORMAT.setParseBigDecimal(true);
    }

    /**
     * Converts amount to Indian currency format WITH symbol (₹)
     * Example: 1234567.5 -> ₹12,34,567.50
     */
    public static String convertToIndianCurrency(BigDecimal amount) {
        try {
            if (amount == null) {
                return "₹0.00";
            }
            return "₹" + INDIAN_CURRENCY_FORMAT.format(amount);
        } catch (Exception ex) {
            Log.error("Error converting amount to Indian currency", ex);
            return "₹0.00";
        }
    }

    /**
     * Converts amount to Indian currency format WITHOUT symbol
     * Example: 1234567.5 -> 12,34,567.50
     */
    public static String convertToIndianCurrencyWithoutSymbol(BigDecimal amount) {
        try {
            if (amount == null) {
                return "0.00";
            }
            return INDIAN_CURRENCY_FORMAT.format(amount);
        } catch (Exception ex) {
            Log.error("Error converting amount to Indian currency", ex);
            return "0.00";
        }
    }

    public static String filename(String reportName, LocalDate fromDate, String clientCode, String extension) {
        int yearStartMonth = 4; // April
        int currentYear = LocalDate.now().getYear();
        int financialYear = (fromDate.getMonthValue() >= yearStartMonth) ? currentYear : currentYear - 1;

        String fyStart = String.valueOf(financialYear).substring(2);
        String fyEnd = String.valueOf(financialYear + 1).substring(2);

        return reportName + "Report_" + clientCode + "_FY" + fyStart + fyEnd + "." + extension;
    }

    public static String filename(String reportName, String fyText, String clientCode, String extension) {
        return reportName + "Report_" + clientCode + "_FY" + fyText + "." + extension;
    }

    public static LocalDateTime parseDateTimeSafe(String value) {
        try {
            if(StringUtils.isNotBlank(value)) {
                return OffsetDateTime.parse(value, DATE_TIME_FORMAT).toLocalDateTime();
            }
        } catch (Exception e) {
            Log.error("Error occurred while parsing date : ", e);
            return null;
        }
        return null;
    }

    public static LocalDateTime parseDateTimeSafe1(String value) {
        try {
            return value != null ? LocalDateTime.parse(value) : null;
        } catch (Exception e) {
            Log.error("Error occurred while parsing date : ", e);
            return null;
        }
    }

    public static BigDecimal parseDecimalSafe(String value) {
        try {
            return value != null ? new BigDecimal(value) : BigDecimal.ZERO;
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Converts LocalDate to dd/MM/yyyy format
     */
    public static String convertToDateFormat(LocalDate date) {
        try {
            if (date == null) {
                return "";
            }
            return date.format(DATE_FORMATTER);
        } catch (Exception ex) {
            Log.error("Error converting date", ex);
            return "";
        }
    }

    /**
     * Overload for LocalDateTime
     */
    public static String convertToDateFormat(LocalDateTime dateTime) {
        try {
            if (dateTime == null) {
                return "";
            }
            return dateTime.toLocalDate().format(DATE_FORMATTER);
        } catch (Exception ex) {
            Log.error("Error converting datetime", ex);
            return "";
        }
    }

    public static String convertToDateTimeFormat(LocalDateTime dateTime) {
        try {
            if (dateTime == null) {
                return "";
            }
            return dateTime.format(DATE_TIME_FORMATTER);
        } catch (Exception ex) {
//            if (logger != null) {
//                logger.error("Error formatting date time", ex);
//            }
            Log.error("Error formatting date time", ex);
            return "";
        }
    }

    public static LocalDateTime parseDateTime(String value) {
        try {
            return LocalDateTime.parse(value, DATE_TIME_FORMATTER);
        } catch (Exception e) {
            Log.error("Error parsing date", e);
            return null;
        }
    }

    public static BigDecimal parseDecimal(String value) {
        try {
            return value == null || value.isBlank()
                    ? BigDecimal.ZERO
                    : new BigDecimal(value);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    public static LocalDate parseDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        return LocalDate.parse(date, DATE_FORMATTER);
    }

}
