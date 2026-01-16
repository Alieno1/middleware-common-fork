package in.codifi.reports.filter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Inject;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.Provider;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.eclipse.microprofile.jwt.JsonWebToken;

import com.fasterxml.jackson.databind.ObjectMapper;

import in.codifi.reports.entity.logs.AccessLogModel;
import in.codifi.reports.repository.AccessLogManager;
import in.codifi.reports.utility.AppConstants;
import io.quarkus.arc.Priority;

@Provider
@Priority(Priorities.USER)
public class AccessLogFilter implements ContainerRequestFilter, ContainerResponseFilter {
	ObjectMapper objectMapper = null;

	@Inject
	io.vertx.core.http.HttpServerRequest req;

	@Inject
	AccessLogManager accessLogManager;

	@Inject
	JsonWebToken idToken;

	/**
	 * Method to capture and single save request and response
	 * 
	 * @param requestContext
	 * @param responseContext
	 */

	private void caputureInSingleShot(ContainerRequestContext requestContext,
			ContainerResponseContext responseContext) {

		String uId = "";
		String clientId = "";

		if (this.idToken.containsClaim("preferred_username")) {
			uId = this.idToken.getClaim("preferred_username").toString();
		}
		if (this.idToken.containsClaim("ucc")) {
			clientId = this.idToken.getClaim("ucc").toString();
		}

		String userId = uId;
		String ucc = clientId;
		String deviceIp = req.remoteAddress().toString();

		ExecutorService pool = Executors.newSingleThreadExecutor();
		pool.execute(new Runnable() {
			@Override
			public void run() {
				try {
					objectMapper = new ObjectMapper();
					objectMapper.registerModule(new JavaTimeModule());

					AccessLogModel accLogModel = new AccessLogModel();
					UriInfo uriInfo = requestContext.getUriInfo();
					MultivaluedMap<String, String> headers = requestContext.getHeaders();
//					if (headers != null) {
					accLogModel.setContentType(headers.getFirst(AppConstants.CONTENT_TYPE));
					accLogModel.setDeviceIp(headers.getFirst("X-Forwarded-For"));
					accLogModel.setDomain(headers.getFirst("Host"));
					accLogModel.setUserAgent(headers.getFirst("User-Agent"));
					accLogModel.setSession(headers.getFirst(AppConstants.AUTHORIZATION));
//					}

					// Calculate Intime and Outime
					Timestamp inTime = (Timestamp) requestContext.getProperty("inTime");

					Timestamp outTime = new Timestamp(System.currentTimeMillis());

					if (inTime != null) {
						accLogModel.setInTime(convertTimestampToMillisWithinHour(inTime));
					}
					accLogModel.setOutTime(convertTimestampToMillisWithinHour(outTime));

					// Calculate elapsed_time (out_time_ms - in_time_ms)
					long elapsedTime = accLogModel.getOutTime() - accLogModel.getInTime();
					accLogModel.setElapsed_time((int) elapsedTime);

					// Set Request Body
					String Reqbody = objectMapper.writeValueAsString(requestContext.getProperty("reqBody"));
					String mainString = "\"\"";
					if (requestContext.getMethod().equalsIgnoreCase("get")) {
						accLogModel.setReqBody("");
					} else if (Reqbody.contains(mainString)) {
						URI fullUri = uriInfo.getRequestUri();
						accLogModel.setReqBody(reqUri(fullUri));
					} else
						accLogModel.setReqBody(Reqbody);

					// Set Response Body
					Object reponseObj = responseContext.getEntity();
					accLogModel.setResBody(objectMapper.writeValueAsString(reponseObj));

					// Set URI
					String fullUri = uri(uriInfo.getRequestUri());
					accLogModel.setUri(fullUri);

					// Set Status Code
					int status_code = responseContext.getStatus();
					accLogModel.setStatusCode(status_code);

//					accLogModel.setDeviceIp(deviceIp);
					accLogModel.setDeviceId("");
					accLogModel.setUserId(userId);
					accLogModel.setUcc(ucc);
					accLogModel.setVendor("");
					accLogModel.setMethod(requestContext.getMethod());
					accLogModel.setModule(AppConstants.MODULE_REPORTS);
					// String source = determineSource(headers);
					accLogModel.setSource("");

					accessLogManager.insertAccessLog(accLogModel);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		pool.shutdown();
	}

	private String reqUri(URI uri) {
		String baseUri = uri.getPath();
		String query = uri.getQuery();
		if (query != null && !query.isEmpty()) {
			return baseUri + query;
		} else {
			return baseUri;
		}
	}

	private String uri(URI uri) {

		String baseUri = uri.getPath();

		baseUri = baseUri.replaceAll("/\\{.*?\\}", "/");

		baseUri = baseUri.replaceAll("/\\d+$", "/"); // This removes trailing numbers from the path

		if (uri.getQuery() != null) {
			baseUri = baseUri.split("\\?")[0]; // This keeps the path and excludes the query part
		}
		return baseUri;
	}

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

	@Override
	public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext)
			throws IOException {
		caputureInSingleShot(requestContext, responseContext);
	}

	@Override
	public void filter(ContainerRequestContext requestContext) throws IOException {
		try {
			requestContext.setProperty("inTime", new Timestamp(System.currentTimeMillis()));
			byte[] body = requestContext.getEntityStream().readAllBytes();

			InputStream stream = new ByteArrayInputStream(body);
			requestContext.setEntityStream(stream);
			String formedReq = new String(body);
			requestContext.setProperty("reqBody", formedReq);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}