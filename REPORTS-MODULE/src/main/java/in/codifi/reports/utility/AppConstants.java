package in.codifi.reports.utility;

import java.util.ArrayList;
import java.util.List;

import org.json.simple.JSONObject;

public class AppConstants {

	public static final String MODULE = "Auth";

	public static final String AUTHORIZATION = "Authorization";
	public static final String CONTENT_TYPE = "Content-Type";

	public static final String SUCCESS_STATUS = "Success";
	public static final String FAILED_STATUS = "Failed";
	public static final String STATUS_OK = "Ok";
	public static final String STATUS_NOT_OK = "Not ok";
	public static final String UNAUTHORIZED = "Unauthorized";
	public static final List<JSONObject> EMPTY_ARRAY = new ArrayList<>();

	/** Below variable are used for odin default x-auth-key constants **/
	public static final String X_AUTH_KEY = "x-auth-key";
	public static final String X_AUTH_KEY_VALUE = "jHFGURSDdoTAT0DhhliA2QxYyJVFF3ULVUIYhK2LAFC4Nzh8qH81YQFA7lIXbIGg";

	public static final String GUEST_USER_ERROR = "Guest User";

	public static final String REST_NO_DATA = "no data";
	public static final String MODULE_LOGIN = "Login";
	public static final String CON_FAILED = "Connection failed, Please try after some time";
	public static final String JSESSONID = "jsessionid";
	public static final String SESSION_EXP = "Session Expired";

	public static final String MODULE_ORDERS = "Orders";

	public static final String MODULE_REPORTS = "Reports";

	public static final String STATUS_INFO = "Info";
	public static final String NEST = "NEST";
}
