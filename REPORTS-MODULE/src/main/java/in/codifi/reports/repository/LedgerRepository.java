package in.codifi.reports.repository;

import in.codifi.reports.model.FinancialYearsForReport;
import in.codifi.reports.model.ReportSegmentsForClient;
import in.codifi.reports.model.TechExcelApiDetailsV1Result;
import in.codifi.reports.model.UserDetailsForReportV1Result;
import io.quarkus.agroal.DataSource;
import io.quarkus.cache.CacheResult;
import io.quarkus.logging.Log;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class LedgerRepository {

    @Inject
    @DataSource("jplus")
    javax.sql.DataSource jplusDataSource;

    @Inject
    @DataSource("comet")
    javax.sql.DataSource cometDataSource;

    @CacheResult(cacheName = "tech-excel-api-details")
    public TechExcelApiDetailsV1Result getTechExcelApiDetails(
            String apiCode,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        // Use JDBC call syntax for stored-procedures and bind params explicitly as SQL DATEs.
        final String sql = "{call [dbo].[GetTechExcelApiDetails](?, ?, ?, ?, ?, ?)}";

        try (Connection con = jplusDataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {
            if (apiCode != null) {
                cs.setString(1, apiCode);
            } else {
                cs.setNull(1, Types.VARCHAR);
            }

            cs.setInt(2, 1);
            cs.setInt(3, 1);
            cs.setInt(4, 0);

            if (fromDate != null) {
                cs.setDate(5, java.sql.Date.valueOf(fromDate));
            } else {
                cs.setNull(5, Types.DATE);
            }
            if (toDate != null) {
                cs.setDate(6, java.sql.Date.valueOf(toDate));
            } else {
                cs.setNull(6, Types.DATE);
            }
            try (ResultSet rs = cs.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                TechExcelApiDetailsV1Result result = new TechExcelApiDetailsV1Result();
                result.setApiCode(rs.getString("ApiCode"));
                result.setHost(rs.getString("Host"));
                result.setPort(rs.getString("Port"));
                result.setDataBaseName(rs.getString("DataBaseName"));
                result.setUserName(rs.getString("UserName"));
                result.setPassword(rs.getString("Password"));
                result.setBaseapi(rs.getString("Baseapi"));
                result.setBaseurl(rs.getString("Baseurl"));
                result.setProject(rs.getString("Project"));
                result.setModule(rs.getString("Module"));

                Date lastNth = rs.getDate("LastNthWorkingDate");
                result.setLastNthWorkingDate(lastNth != null ? lastNth.toLocalDate() : null);

                int currentFy = rs.getInt("CurrentFinacialYear");
                result.setCurrentFinancialYear(rs.wasNull() ? null : currentFy);

                int fy = rs.getInt("FinancialYear");
                result.setFinancialYear(rs.wasNull() ? null : fy);

                Date nextNth = rs.getDate("NextNthWorkingDate");
                result.setNextNthWorkingDate(nextNth != null ? nextNth.toLocalDate() : null);

                result.setFyText(rs.getString("FYText"));
                result.setFyFullText(rs.getString("FYFullText"));

                return result;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error executing GetTechExcelApiDetails", e);
        }
    }

    @CacheResult(cacheName = "user-details")
    public UserDetailsForReportV1Result fetchUserDetails(String clientCode) {

        String sql = "{ call dbo.GetUserDetailsForReport_V1(?) }";

        try (Connection con = cometDataSource.getConnection();
             CallableStatement cs = con.prepareCall(sql)) {

            cs.setString(1, clientCode);

            try (ResultSet rs = cs.executeQuery()) {
                if (rs.next()) {
                    UserDetailsForReportV1Result result =
                            new UserDetailsForReportV1Result();
                    result.setClientCode(rs.getString("ClientCode"));
                    result.setSubBrokerCode(rs.getString("SubBrokerCode"));
                    result.setClientName(rs.getString("ClientName"));
                    result.setClientMobileNo(rs.getString("ClientMobileNo"));
                    result.setFamilyGroup(rs.getString("FamilyGroup"));
                    result.setEmail(rs.getString("Email"));
                    result.setRmCode(rs.getString("RMCode"));
                    result.setBranchCode(rs.getString("BranchCode"));
                    result.setClientAddress(rs.getString("ClientAddress"));

                    return result;
                }
            }
        } catch (Exception ex) {
            Log.error("Error executing fetchReportSegmentsForClient. ", ex);
            ex.printStackTrace();
            throw new RuntimeException("Error executing fetchUserDetails", ex);
        }
        return null;
    }

    public List<ReportSegmentsForClient> fetchReportSegmentsForClient(String clientCode) throws Exception {

        List<ReportSegmentsForClient> list = new ArrayList<>();

        String sql = "EXEC Comet.dbo.ListReportSegmentsForClient_V1 @ClientCode = ?";

        try (Connection con = cometDataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clientCode);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReportSegmentsForClient obj = new ReportSegmentsForClient();
                    obj.setDisplayName(rs.getString("DisplayName"));
                    obj.setCode(rs.getString("Code"));
                    obj.setSegment(rs.getString("Segment"));
                    obj.setClientCode(rs.getString("ClientCode"));

                    list.add(obj);
                }
            }
        } catch (Exception ex) {
            Log.error("Error executing fetchReportSegmentsForClient. ", ex);
            ex.printStackTrace();
            throw new RuntimeException("Error executing fetchReportSegmentsForClient", ex);
        }
        return list;
    }

    @CacheResult(cacheName = "financial-years")
    public List<FinancialYearsForReport> fetchFinancialYearsForReport() throws Exception {

        List<FinancialYearsForReport> list = new ArrayList<>();

        try (Connection con = cometDataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("EXEC ListFinancialYearsForReport_V1");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                FinancialYearsForReport obj = new FinancialYearsForReport();
                obj.setFyFullYearText(rs.getString("FYFullYearText"));
                obj.setFyStartDate(rs.getDate("FYStartDate").toLocalDate());
                obj.setFyEndDate(rs.getDate("FYEndDate").toLocalDate());
                obj.setFyMarketStartDate(rs.getDate("FYMarketStartDate").toLocalDate());
                obj.setFyMarketEndDate(rs.getDate("FYMarketEndDate").toLocalDate());

                list.add(obj);
            }
        }

        return list;
    }

}

