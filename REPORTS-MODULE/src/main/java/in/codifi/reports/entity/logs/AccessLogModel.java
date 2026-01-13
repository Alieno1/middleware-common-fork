package in.codifi.reports.entity.logs;

import java.sql.Timestamp;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccessLogModel {

	private long id;
	private String uri;
	private String url;
	private String ucc;
	private String userId;
	private String reqId;
	private String source;
	private String vendor;
	private int inTime;
	private int outTime;
	private long lagTime;
	private String module;
	private String method;
	private String reqBody;
	private String resBody;
	private String deviceIp;
	private String userAgent;
	private String domain;
	private String contentType;
	private String tableName;
	private String session;
	private int elapsed_time;
	private Timestamp createdOn;
	private Timestamp updatedOn;
	private Timestamp totalTime;

	private String deviceId;
	private int statusCode;
	private String app;
}
