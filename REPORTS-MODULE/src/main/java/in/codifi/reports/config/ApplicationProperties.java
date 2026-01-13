package in.codifi.reports.config;

import javax.enterprise.context.ApplicationScoped;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import lombok.Getter;
import lombok.Setter;

@ApplicationScoped
@Getter
@Setter
public class ApplicationProperties {

	@ConfigProperty(name = "appconfig.tr.url.placeorder")
	private String placeOrder;

	@ConfigProperty(name = "appconfig.tr.url.orderbook")
	private String orderBook;

	@ConfigProperty(name = "appconfig.tr.url.placebracketorder")
	private String placeBracketOrder;

	@ConfigProperty(name = "appconfig.tr.url.cancelorder")
	private String cancelOrder;

	@ConfigProperty(name = "appconfig.tr.url.tradebook")
	private String tradeBook;

	@ConfigProperty(name = "appconfig.tr.url.getmargin")
	private String getMargin;

	@ConfigProperty(name = "appconfig.tr.url.modifyorder")
	private String modifyOrder;

	@ConfigProperty(name = "appconfig.tr.url.orderhistory")
	private String orderHistory;

	@ConfigProperty(name = "appconfig.tr.url.possqroff")
	private String posSqrOff;

	@ConfigProperty(name = "appconfig.tr.url.exitbracketorder")
	private String exitBracketOrder;

	@ConfigProperty(name = "appconfig.tr.url.exitcoverorder")
	private String exitCoverOrder;

	@ConfigProperty(name = "appconfig.tr.url.gttorderbook")
	private String gttorderbook;

	@ConfigProperty(name = "appconfig.tr.url.placeGttOrder")
	private String placeGttOrder;

	// Push notification
	@ConfigProperty(name = "appconfig.push.fcmbaseurl")
	private String fcmBaseUrl;

	@ConfigProperty(name = "appconfig.push.fcm.apikey")
	private String fcmApiKey;

	@ConfigProperty(name = "appconfig.tr.url.initalkey")
	private String intialKey;

	@ConfigProperty(name = "appconfig.tr.url.getpreauthenticationkey")
	private String preAuthenticationKey;

	@ConfigProperty(name = "appconfig.tr.url.validatepassword")
	private String validatePassword;

	@ConfigProperty(name = "appconfig.tr.url.validateanswer")
	private String validateAnswer;

	@ConfigProperty(name = "appconfig.tr.url.defaultlogin")
	private String defaultLogin;

	@ConfigProperty(name = "appconfig.tr.url.useraccountdetail")
	private String userAccountDetail;

	@ConfigProperty(name = "appconfig.tr.url.forgetpassword")
	private String forgetPassword;

	@ConfigProperty(name = "appconfig.tr.url.unblockuser")
	private String unblockUser;

	@ConfigProperty(name = "appconfig.tr.url.changepwd")
	private String changepwd;

	@ConfigProperty(name = "appconfig.tr.url.saveans")
	private String saveAns;

	@ConfigProperty(name = "appconfig.tr.url.validatetrotp")
	private String validateTROtp;

	@ConfigProperty(name = "appconfig.tr.url.getusersession")
	private String getUserSession;

}
