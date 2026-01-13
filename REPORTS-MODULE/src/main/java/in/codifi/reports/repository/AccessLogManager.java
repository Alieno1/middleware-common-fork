package in.codifi.reports.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import javax.sql.DataSource;

import in.codifi.reports.cache.AccessLogCache;
import in.codifi.reports.entity.logs.AccessLogModel;
import in.codifi.reports.entity.logs.RestAccessLogModel;
import in.codifi.reports.utility.AppConstants;
import in.codifi.reports.utility.StringUtil;
import io.quarkus.logging.Log;

@ApplicationScoped
public class AccessLogManager {
	@Named("logs")
	@Inject
	DataSource dataSource;

	/**
	 * method to insert access log
	 * 
	 * @author SowmiyaThangaraj
	 * @param accLogModel
	 */

	public void insertAccessLog(AccessLogModel accLogModel) {
		long currentTimeMillis = System.currentTimeMillis();

		// Create a SimpleDateFormat for the "ddMMYYYY" and "HH" formats
		SimpleDateFormat dayFormat = new SimpleDateFormat("ddMMyyyy");
		SimpleDateFormat hourFormat = new SimpleDateFormat("HH");

		// Format the current time into a date string (day and hour)
		String date = dayFormat.format(new Date(currentTimeMillis)); // Day in ddMMyyyy format
		String hour = hourFormat.format(new Date(currentTimeMillis)); // Hour in HH format

		// Construct the table name dynamically using the formatted date and hour
		String tableName = "tbl_" + date + "_access_log_" + hour;

		// Set the table name in the AccessLogModel object
		accLogModel.setTableName(tableName);

		List<AccessLogModel> cacheAccessLogModels = new ArrayList<>(AccessLogCache.getInstance().getBatchAccessModel());
		if (cacheAccessLogModels.size() > 0) {
			if (cacheAccessLogModels.get(0).getTableName().equalsIgnoreCase(tableName)) {
				AccessLogCache.getInstance().getBatchAccessModel().add(accLogModel);
			} else {
				AccessLogCache.getInstance().getBatchAccessModel().clear();
				AccessLogCache.getInstance().setBatchAccessModel(new ArrayList<>());
				insertBatchAccessLog(cacheAccessLogModels);
				AccessLogCache.getInstance().getBatchAccessModel().add(accLogModel);
			}
		} else {
			AccessLogCache.getInstance().getBatchAccessModel().add(accLogModel);
		}

		if (AccessLogCache.getInstance().getBatchAccessModel().size() >= 5) {
			List<AccessLogModel> accessLogModels = new ArrayList<>(AccessLogCache.getInstance().getBatchAccessModel());
			AccessLogCache.getInstance().getBatchAccessModel().clear();
			AccessLogCache.getInstance().setBatchAccessModel(new ArrayList<>());
			insertBatchAccessLog(accessLogModels);
		}
	}

	/**
	 * Method to insert batch access log
	 * 
	 * @author Dinesh Kumar
	 * @param batchLogs
	 */
	public void insertBatchAccessLog(List<AccessLogModel> batchLogs) {

		ExecutorService pool = Executors.newSingleThreadExecutor();
		pool.execute(new Runnable() {
			PreparedStatement statement = null;
			Connection connection = null;

			public void run() {
				try {
					connection = dataSource.getConnection();
					if (batchLogs != null && batchLogs.size() > 0) {
						String insertQuery = "INSERT INTO " + batchLogs.get(0).getTableName() + " "
								+ " (uri,user_id, ucc,domain, source, vendor, in_time, out_time, module, method, req_body,"
								+ " res_body, device_ip, device_id,user_agent, content_type,status_code, session,elapsed_time,app ) VALUES (?,?,?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
						statement = connection.prepareStatement(insertQuery);
						for (AccessLogModel accLogModel : batchLogs) {
							int paramPos = 1;
							statement.setString(paramPos++, accLogModel.getUri());
							statement.setString(paramPos++, accLogModel.getUserId());
							statement.setString(paramPos++, accLogModel.getUcc());
							statement.setString(paramPos++, accLogModel.getDomain());
							statement.setString(paramPos++, accLogModel.getSource());
							statement.setString(paramPos++, accLogModel.getVendor());
							statement.setLong(paramPos++, accLogModel.getInTime());
							statement.setLong(paramPos++, accLogModel.getOutTime());
							statement.setString(paramPos++, accLogModel.getModule());
							statement.setString(paramPos++, accLogModel.getMethod());
							statement.setString(paramPos++, accLogModel.getReqBody());
							String respBody = "";
							int maxLength = 8192;
							if (StringUtil.isNotNullOrEmpty(accLogModel.getResBody())
									&& accLogModel.getResBody().length() > maxLength) {
								respBody = accLogModel.getResBody().substring(0, maxLength);
							} else {
								respBody = accLogModel.getResBody();
							}
							statement.setString(paramPos++, respBody);
							statement.setString(paramPos++, accLogModel.getDeviceIp());
							statement.setString(paramPos++, accLogModel.getDeviceId());
							statement.setString(paramPos++, accLogModel.getUserAgent());
							statement.setString(paramPos++, accLogModel.getContentType());
							statement.setLong(paramPos++, accLogModel.getStatusCode());
							statement.setString(paramPos++, accLogModel.getSession());
							statement.setLong(paramPos++, accLogModel.getElapsed_time());
							statement.setString(paramPos++, accLogModel.getApp());

							statement.addBatch();
						}
						statement.executeBatch();
					}
					statement.close();
					connection.close();
				} catch (Exception e) {
					Log.error("Nest - Orders - insertAccessLog -" + e);
				} finally {
					try {
						if (statement != null) {
							statement.close();
						}
						if (connection != null) {
							connection.close();
						}
					} catch (Exception e) {
						Log.error("Nest - Orders - insertAccessLog -" + e);
					}
				}
			}
		});
	}

	/**
	 * Method to insert Rest Access Log
	 * 
	 * @author Vinitha
	 * @param tableName
	 * @param batchLogs
	 */
	public void insertRestAccessLog(RestAccessLogModel accLogModel) {
		long currentTimeMillis = System.currentTimeMillis();

		SimpleDateFormat dayFormat = new SimpleDateFormat("ddMMyyyy");
		SimpleDateFormat hourFormat = new SimpleDateFormat("HH");

		String date = dayFormat.format(new Date(currentTimeMillis));
		String hour = hourFormat.format(new Date(currentTimeMillis));

		String tableName = "tbl_" + date + "_rest_access_log_" + hour;

		accLogModel.setTableName(tableName);

		List<RestAccessLogModel> cacheAccessLogModels = new ArrayList<>();
		if (cacheAccessLogModels.size() > 0) {
			if (cacheAccessLogModels.get(0).getTableName().equalsIgnoreCase(tableName)) {
				AccessLogCache.getInstance().getBatchRestAccessModel().add(accLogModel);
			} else {
				AccessLogCache.getInstance().getBatchRestAccessModel().clear();
				AccessLogCache.getInstance().setBatchRestAccessModel(new ArrayList<>());
				insertBatchRestAccessLog(tableName, cacheAccessLogModels);
				AccessLogCache.getInstance().getBatchRestAccessModel().add(accLogModel);
			}
		} else {
			AccessLogCache.getInstance().getBatchRestAccessModel().add(accLogModel);
		}
		if (AccessLogCache.getInstance().getBatchRestAccessModel().size() >= 1) {
			List<RestAccessLogModel> accessLogModels = new ArrayList<>(
					AccessLogCache.getInstance().getBatchRestAccessModel());
			AccessLogCache.getInstance().getBatchRestAccessModel().clear();
			AccessLogCache.getInstance().setBatchRestAccessModel(new ArrayList<>());
			insertBatchRestAccessLog(tableName, accessLogModels);
		}
	}

	/**
	 * Method to insert batch Rest Access Log
	 *
	 * @author Dinesh kumar
	 * @param tableName
	 * @param batchLogs
	 */
	public void insertBatchRestAccessLog(String tableName, List<RestAccessLogModel> logsData) {

		ExecutorService pool = Executors.newSingleThreadExecutor();
		pool.execute(new Runnable() {
			PreparedStatement statement = null;
			Connection connection = null;

			@Override
			public void run() {
				List<RestAccessLogModel> batchLogs = new ArrayList<>();
				batchLogs = logsData;
				try {
					connection = dataSource.getConnection();
					if (batchLogs != null && batchLogs.size() > 0) {

						String insertQuery = "INSERT INTO " + tableName
								+ "(user_id, url, in_time, out_time, total_time, module,"
								+ " method, req_body, res_body , account_id , source , vendor, status_code) VALUES ( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

						statement = connection.prepareStatement(insertQuery);
						for (RestAccessLogModel accLogModel : batchLogs) {
							int paramPos = 1;
							statement.setString(paramPos++, accLogModel.getUserId());
							statement.setString(paramPos++, accLogModel.getUrl());
							statement.setInt(paramPos++, convertTimestampToMillisWithinHour(accLogModel.getInTime()));
							statement.setInt(paramPos++, convertTimestampToMillisWithinHour(accLogModel.getOutTime()));
							statement.setString(paramPos++, accLogModel.getTotalTime());
							statement.setString(paramPos++, accLogModel.getModule());
							statement.setString(paramPos++, accLogModel.getMethod());
							statement.setString(paramPos++, accLogModel.getReqBody());
							String respBody = "";
							int maxLength = 8192;
							if (StringUtil.isNotNullOrEmpty(accLogModel.getResBody())
									&& accLogModel.getResBody().length() > maxLength) {
								respBody = accLogModel.getResBody().substring(0, maxLength);
							} else {
								respBody = accLogModel.getResBody();
							}
							statement.setString(paramPos++, respBody);

							statement.setString(paramPos++, accLogModel.getAccountId());
							statement.setString(paramPos++, accLogModel.getSource());
							statement.setString(paramPos++, AppConstants.NEST);
							statement.setInt(paramPos++, accLogModel.getStatusCode());

							statement.addBatch();
						}
						statement.executeBatch();
					} else {
						System.out.println("0");
					}

					statement.close();
					connection.close();
				} catch (Exception e) {
					Log.error("Nest - Orders - insertRestAccessLog -" + e);
				} finally {
					try {
						if (statement != null) {
							statement.close();
						}
						if (connection != null) {
							connection.close();
						}
					} catch (Exception e) {
						Log.error("Nest - Orders - insertRestAccessLog -" + e);
					}
				}
			}
		});
	}

	/**
	 * Method to convert Time into Ms
	 * 
	 * @author Vinitha
	 * @param tableName
	 * @param batchLogs
	 */
	private int convertTimestampToMillisWithinHour(Timestamp timestamp) {
		if (timestamp == null) {
			return 0;
		}
		LocalDateTime dateTime = timestamp.toLocalDateTime();
		int minutes = dateTime.getMinute();
		int seconds = dateTime.getSecond();
		int milliseconds = dateTime.getNano() / 1_000_000;
		int time = ((minutes * 60 * 1000) + (seconds * 1000) + milliseconds);
		return time;
	}

}