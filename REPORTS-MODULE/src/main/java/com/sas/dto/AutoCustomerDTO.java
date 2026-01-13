package com.sas.dto;

import java.io.Serializable;
import java.security.PrivateKey;
import java.security.PublicKey;

import org.json.simple.JSONObject;

/**
 * @author GOWRI SANKAR R
 *
 */

public class AutoCustomerDTO implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 
	 */
	private String userId;
	private String accountId;
	private String password;
	private String newPassword;
	private String oldPassword;
	private String userSessionID;
	private String userToken;
	private PublicKey publicKey4;
	private String stringPkey4;
	private PublicKey publicKey3;
	private String stringPkey3;
	private PrivateKey privatekey2;
	private String stringPK2;
	private String tomcatcount;
	private String stat;
	private String tdata;
	private String sQuestions;
	private String Emsg;
	private String sCount;
	private String sIndex;
	private String ques_Ans;
	private String answer1;
	private String answer2;
	private String sUserToken;
	private String sPasswordReset;
	private String message;
	private String exch;
	private String symbol;
	private String mwName;
	private String email;
	private String pan;
	private String list;
	private String preLogin;
	private DefaultLoginDTO userSettingDto;
	private boolean is_mob;
	private String dob;
	private String scripList;
	private JSONObject validAnsResponse;
	private String webSocketID;
	private int authorizationStatus;
	private long expiryDate;
	private String userApiKey;
	private int vendorId;
	private String vendorApiKey;
	private String vendorSecret;
	private String deviceId;
	private String loginType;
	private String callBackUrl;
	private String loginMode;
	private String vendor;
	private String authCode;
	private String version;
	private boolean isV2;
	private String checkSum;
	private String fcmToken;
	private String imei;
	private String source;
	private String userData;
	private String userDataNew;
	private String tOtp;

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getAccountId() {
		return accountId;
	}

	public void setAccountId(String accountId) {
		this.accountId = accountId;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getOldPassword() {
		return oldPassword;
	}

	public void setOldPassword(String oldPassword) {
		this.oldPassword = oldPassword;
	}

	public String getUserSessionID() {
		return userSessionID;
	}

	public void setUserSessionID(String userSessionID) {
		this.userSessionID = userSessionID;
	}

	public String getUserToken() {
		return userToken;
	}

	public void setUserToken(String userToken) {
		this.userToken = userToken;
	}

	public PublicKey getPublicKey4() {
		return publicKey4;
	}

	public void setPublicKey4(PublicKey publicKey4) {
		this.publicKey4 = publicKey4;
	}

	public String getStringPkey4() {
		return stringPkey4;
	}

	public void setStringPkey4(String stringPkey4) {
		this.stringPkey4 = stringPkey4;
	}

	public PublicKey getPublicKey3() {
		return publicKey3;
	}

	public void setPublicKey3(PublicKey publicKey3) {
		this.publicKey3 = publicKey3;
	}

	public String getStringPkey3() {
		return stringPkey3;
	}

	public void setStringPkey3(String stringPkey3) {
		this.stringPkey3 = stringPkey3;
	}

	public PrivateKey getPrivatekey2() {
		return privatekey2;
	}

	public void setPrivatekey2(PrivateKey privatekey2) {
		this.privatekey2 = privatekey2;
	}

	public String getStringPK2() {
		return stringPK2;
	}

	public void setStringPK2(String stringPK2) {
		this.stringPK2 = stringPK2;
	}

	public String getTomcatcount() {
		return tomcatcount;
	}

	public void setTomcatcount(String tomcatcount) {
		this.tomcatcount = tomcatcount;
	}

	public String getStat() {
		return stat;
	}

	public void setStat(String stat) {
		this.stat = stat;
	}

	public String getTdata() {
		return tdata;
	}

	public void setTdata(String tdata) {
		this.tdata = tdata;
	}

	public String getsQuestions() {
		return sQuestions;
	}

	public void setsQuestions(String sQuestions) {
		this.sQuestions = sQuestions;
	}

	public String getEmsg() {
		return Emsg;
	}

	public void setEmsg(String emsg) {
		Emsg = emsg;
	}

	public String getsCount() {
		return sCount;
	}

	public void setsCount(String sCount) {
		this.sCount = sCount;
	}

	public String getsIndex() {
		return sIndex;
	}

	public void setsIndex(String sIndex) {
		this.sIndex = sIndex;
	}

	public String getQues_Ans() {
		return ques_Ans;
	}

	public void setQues_Ans(String ques_Ans) {
		this.ques_Ans = ques_Ans;
	}

	public String getAnswer1() {
		return answer1;
	}

	public void setAnswer1(String answer1) {
		this.answer1 = answer1;
	}

	public String getAnswer2() {
		return answer2;
	}

	public void setAnswer2(String answer2) {
		this.answer2 = answer2;
	}

	public String getsUserToken() {
		return sUserToken;
	}

	public void setsUserToken(String sUserToken) {
		this.sUserToken = sUserToken;
	}

	public String getsPasswordReset() {
		return sPasswordReset;
	}

	public void setsPasswordReset(String sPasswordReset) {
		this.sPasswordReset = sPasswordReset;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getExch() {
		return exch;
	}

	public void setExch(String exch) {
		this.exch = exch;
	}

	public String getSymbol() {
		return symbol;
	}

	public void setSymbol(String symbol) {
		this.symbol = symbol;
	}

	public String getMwName() {
		return mwName;
	}

	public void setMwName(String mwName) {
		this.mwName = mwName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPan() {
		return pan;
	}

	public void setPan(String pan) {
		this.pan = pan;
	}

	public String getList() {
		return list;
	}

	public void setList(String list) {
		this.list = list;
	}

	public String getPreLogin() {
		return preLogin;
	}

	public void setPreLogin(String preLogin) {
		this.preLogin = preLogin;
	}

	public DefaultLoginDTO getUserSettingDto() {
		return userSettingDto;
	}

	public void setUserSettingDto(DefaultLoginDTO userSettingDto) {
		this.userSettingDto = userSettingDto;
	}

	public boolean isIs_mob() {
		return is_mob;
	}

	public void setIs_mob(boolean is_mob) {
		this.is_mob = is_mob;
	}

	public String getDob() {
		return dob;
	}

	public void setDob(String dob) {
		this.dob = dob;
	}

	public String getScripList() {
		return scripList;
	}

	public void setScripList(String scripList) {
		this.scripList = scripList;
	}

	public JSONObject getValidAnsResponse() {
		return validAnsResponse;
	}

	public void setValidAnsResponse(JSONObject validAnsResponse) {
		this.validAnsResponse = validAnsResponse;
	}

	public String getWebSocketID() {
		return webSocketID;
	}

	public void setWebSocketID(String webSocketID) {
		this.webSocketID = webSocketID;
	}

	public int getAuthorizationStatus() {
		return authorizationStatus;
	}

	public void setAuthorizationStatus(int authorizationStatus) {
		this.authorizationStatus = authorizationStatus;
	}

	public long getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(long expiryDate) {
		this.expiryDate = expiryDate;
	}

	public String getUserApiKey() {
		return userApiKey;
	}

	public void setUserApiKey(String userApiKey) {
		this.userApiKey = userApiKey;
	}

	public int getVendorId() {
		return vendorId;
	}

	public void setVendorId(int vendorId) {
		this.vendorId = vendorId;
	}

	public String getVendorApiKey() {
		return vendorApiKey;
	}

	public void setVendorApiKey(String vendorApiKey) {
		this.vendorApiKey = vendorApiKey;
	}

	public String getVendorSecret() {
		return vendorSecret;
	}

	public void setVendorSecret(String vendorSecret) {
		this.vendorSecret = vendorSecret;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public String getLoginType() {
		return loginType;
	}

	public void setLoginType(String loginType) {
		this.loginType = loginType;
	}

	public String getCallBackUrl() {
		return callBackUrl;
	}

	public void setCallBackUrl(String callBackUrl) {
		this.callBackUrl = callBackUrl;
	}

	public String getLoginMode() {
		return loginMode;
	}

	public void setLoginMode(String loginMode) {
		this.loginMode = loginMode;
	}

	public String getVendor() {
		return vendor;
	}

	public void setVendor(String vendor) {
		this.vendor = vendor;
	}

	public String getAuthCode() {
		return authCode;
	}

	public void setAuthCode(String authCode) {
		this.authCode = authCode;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public boolean isV2() {
		return isV2;
	}

	public void setV2(boolean isV2) {
		this.isV2 = isV2;
	}

	public String getCheckSum() {
		return checkSum;
	}

	public void setCheckSum(String checkSum) {
		this.checkSum = checkSum;
	}

	public String getFcmToken() {
		return fcmToken;
	}

	public void setFcmToken(String fcmToken) {
		this.fcmToken = fcmToken;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getUserData() {
		return userData;
	}

	public void setUserData(String userData) {
		this.userData = userData;
	}

	public String getUserDataNew() {
		return userDataNew;
	}

	public void setUserDataNew(String userDataNew) {
		this.userDataNew = userDataNew;
	}

	public String gettOtp() {
		return tOtp;
	}

	public void settOtp(String tOtp) {
		this.tOtp = tOtp;
	}

}
