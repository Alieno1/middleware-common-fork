package in.codifi.reports.utility;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.security.DigestException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.KeyManagementException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Random;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.enterprise.context.ApplicationScoped;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import javax.xml.bind.DatatypeConverter;

import org.bouncycastle.util.encoders.Hex;

@SuppressWarnings("unchecked")
@ApplicationScoped
public class CommonUtils {

	static Random randomNumberGenerator = new Random();
	private static final String ALPHA_NUMERIC_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

	public static void trustedManagement() {
		try {
			TrustManager[] trustAllCerts = new TrustManager[] { new X509TrustManager() {
				public java.security.cert.X509Certificate[] getAcceptedIssuers() {
					return null;
				}

				public void checkClientTrusted(X509Certificate[] certs, String authType) {
				}

				public void checkServerTrusted(X509Certificate[] certs, String authType) {
				}
			} };
			SSLContext sc = SSLContext.getInstance("SSL");
			sc.init(null, trustAllCerts, new java.security.SecureRandom());
			HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
			HostnameVerifier allHostsValid = new HostnameVerifier() {

				public boolean verify(String hostname, SSLSession session) {
					return true;
				}
			};
			HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
		} catch (

		NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (KeyManagementException e) {
			e.printStackTrace();
		}
	}

	public static String randomAlphaNumeric(int count) {
		StringBuilder builder = new StringBuilder();
		while (count-- != 0) {
			int character = (int) (Math.random() * ALPHA_NUMERIC_STRING.length());
			builder.append(ALPHA_NUMERIC_STRING.charAt(character));
		}
		return builder.toString();
	}

	public static String encryptWithSHA256(String input) {
		String response = "";
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(input.getBytes("UTF-8"));
			response = DatatypeConverter.printHexBinary(hash).toLowerCase();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return response;
	}

	/**
	 * Method to encrypt the user API key and encrypted key using SHA256 algorithm
	 * and store it in caches
	 * 
	 * @param pObject
	 * @return
	 * @author Dinesh
	 */
	public String generateSHAKey(String pUserId, String authCode, String apiSecret) {
		String encSHAKey = null;
		try {
			String ALPHA_NUMERIC_STRING = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
			StringBuilder builder = new StringBuilder();
			int count = 32;
			while (count-- != 0) {
				int character = (int) (Math.random() * ALPHA_NUMERIC_STRING.length());
				builder.append(ALPHA_NUMERIC_STRING.charAt(character));
			}
			String data = pUserId + authCode + apiSecret;
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(data.getBytes("UTF-8"));
			encSHAKey = DatatypeConverter.printHexBinary(hash);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return encSHAKey;
	}

	/**
	 * 
	 * @param secret
	 * @param cipherText
	 * @return
	 */
	public String decrypto(String cipherText, String secret) {
		byte[] cipherData = java.util.Base64.getDecoder().decode(cipherText);
		byte[] saltData = Arrays.copyOfRange(cipherData, 8, 16);
		String decryptedText = null;
		try {
			MessageDigest md5 = MessageDigest.getInstance("MD5");

			final byte[][] keyAndIV = GenerateKeyAndIV(32, 16, 1, saltData, secret.getBytes(StandardCharsets.UTF_8),
					md5);
			SecretKeySpec key = new SecretKeySpec(keyAndIV[0], "AES");
			IvParameterSpec iv = new IvParameterSpec(keyAndIV[1]);

			byte[] encrypted = Arrays.copyOfRange(cipherData, 16, cipherData.length);
			Cipher aesCBC = Cipher.getInstance("AES/CBC/PKCS5Padding");
			aesCBC.init(Cipher.DECRYPT_MODE, key, iv);
			byte[] decryptedData = aesCBC.doFinal(encrypted);
			decryptedText = new String(decryptedData, StandardCharsets.UTF_8);
		} catch (NoSuchAlgorithmException e) {
			e.printStackTrace();
		} catch (InvalidKeyException e) {
			e.printStackTrace();
		} catch (InvalidAlgorithmParameterException e) {
			e.printStackTrace();
		} catch (NoSuchPaddingException e) {
			e.printStackTrace();
		} catch (IllegalBlockSizeException e) {
			e.printStackTrace();
		} catch (BadPaddingException e) {
			e.printStackTrace();
		}
		return decryptedText;
	}

	/**
	 * Generates a key and an initialization vector (IV) with the given salt and
	 * password.
	 * <p>
	 * This method is equivalent to OpenSSL's EVP_BytesToKey function (see
	 * https://github.com/openssl/openssl/blob/master/crypto/evp/evp_key.c). By
	 * default, OpenSSL uses a single iteration, MD5 as the algorithm and UTF-8
	 * encoded password data.
	 * </p>
	 * 
	 * @param keyLength  the length of the generated key (in bytes)
	 * @param ivLength   the length of the generated IV (in bytes)
	 * @param iterations the number of digestion rounds
	 * @param salt       the salt data (8 bytes of data or <code>null</code>)
	 * @param password   the password data (optional)
	 * @param md         the message digest algorithm to use
	 * @return an two-element array with the generated key and IV
	 */
	private byte[][] GenerateKeyAndIV(int keyLength, int ivLength, int iterations, byte[] salt, byte[] password,
			MessageDigest md) {

		int digestLength = md.getDigestLength();
		int requiredLength = (keyLength + ivLength + digestLength - 1) / digestLength * digestLength;
		byte[] generatedData = new byte[requiredLength];
		int generatedLength = 0;

		try {
			md.reset();

			// Repeat process until sufficient data has been generated
			while (generatedLength < keyLength + ivLength) {

				// Digest data (last digest if available, password data, salt if
				// available)
				if (generatedLength > 0)
					md.update(generatedData, generatedLength - digestLength, digestLength);
				md.update(password);
				if (salt != null)
					md.update(salt, 0, 8);
				md.digest(generatedData, generatedLength, digestLength);

				// additional rounds
				for (int i = 1; i < iterations; i++) {
					md.update(generatedData, generatedLength, digestLength);
					md.digest(generatedData, generatedLength, digestLength);
				}

				generatedLength += digestLength;
			}

			// Copy key and IV into separate byte arrays
			byte[][] result = new byte[2][];
			result[0] = Arrays.copyOfRange(generatedData, 0, keyLength);
			if (ivLength > 0)
				result[1] = Arrays.copyOfRange(generatedData, keyLength, keyLength + ivLength);

			return result;

		} catch (DigestException e) {
			throw new RuntimeException(e);

		} finally {
			// Clean out temporary data
			Arrays.fill(generatedData, (byte) 0);
		}
	}

	// hashing keys
	public String hashData(String data) throws NoSuchAlgorithmException, UnsupportedEncodingException {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		byte[] digest = md.digest(data.getBytes());
		String hashedData = Hex.toHexString(digest);
		return hashedData;
	}

	// hashing password 1000 iterations
	public String hashData1(String data) throws NoSuchAlgorithmException, UnsupportedEncodingException {
		MessageDigest md = MessageDigest.getInstance("SHA-256");
		byte[] digest = md.digest(data.getBytes());

		for (int i = 1; i <= 999; i++) {
			digest = md.digest(digest);
		}
		String hashedData = Hex.toHexString(digest);
		return hashedData;
	}

	/**
	 * to get seconds between current time and midnight
	 * 
	 * @return
	 */
	public int getExpiryInSeconds() {
		Calendar now = Calendar.getInstance();
		Calendar midnight = Calendar.getInstance();
		midnight.add(Calendar.DATE, 1);
		midnight.set(Calendar.HOUR_OF_DAY, 0);
		midnight.set(Calendar.MINUTE, 0);
		midnight.set(Calendar.SECOND, 0);
		midnight.set(Calendar.MILLISECOND, 0);
		long millisecond = midnight.getTime().getTime() - now.getTime().getTime();
		int second = (int) (millisecond / 1000);
		return second;
	}

	/**
	 * Method to generate OTP
	 * 
	 * @author Gowrisankar
	 * @return
	 */
	public String generateOTP() {
//		int otp = randomNumberGenerator.nextInt(999999);
//		return String.format("%06d", otp);
		String otp = "123456";
		return otp;
	}

	/**
	 * Method to Send OTP Message
	 * 
	 * @author Gowrisankar
	 * @param otp
	 * @param mobile
	 * @param message
	 * @return
	 */
//	public boolean sendOTPMessage(String otp, String mobile, String message, String userName) {
//		try {
//			HttpURLConnection conn = null;
//			JSONObject json = new JSONObject();
//			json.put("apikey", props.getApiKey());
//			json.put("senderid", props.getSenderId());
//			json.put("number", mobile);
//			json.put("message", "Dear " + userName + ", " + otp + message);
//			URL url = new URL(props.getUrl());
//			conn = (HttpURLConnection) url.openConnection();
//			conn.setRequestMethod("POST");
//			conn.setRequestProperty("Content-Type", "application/json");
//			conn.setDoOutput(true);
//			try (OutputStream os = conn.getOutputStream()) {
//				byte[] input = json.toString().getBytes("utf-8");
//				os.write(input, 0, input.length);
//			}
//			if (conn.getResponseCode() != 200) {
//				throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
//			}
//			BufferedReader br1 = new BufferedReader(new InputStreamReader((conn.getInputStream())));
//			String output;
//			while ((output = br1.readLine()) != null) {
//				Object object = JSONValue.parse(output);
//			}
//			return true;
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//		return false;
//	}

//	/**
//	 * Method to Send OTP Message
//	 * 
//	 * @author Gowrisankar
//	 * @param otp
//	 * @param mobile
//	 * @param message
//	 * @return
//	 */
//	public boolean sendOTPMessage(String otp, String mobile, String message, String userName) {
//		try {
//			if (HazelcastConfig.getInstance().getOtpMessageSettings().get(AppConstants.MESSAGE_SETTINGS) != null) {
//				long messageSetting = HazelcastConfig.getInstance().getOtpMessageSettings()
//						.get(AppConstants.MESSAGE_SETTINGS);
//				if (messageSetting == 0) {
//					Random random = new Random();
//					int randomNum = random.nextInt(1000);
//					if (randomNum % 2 == 0) {
//						sendAirtelMessage(otp, mobile, message, userName);
//					} else {
//						sendMtalkzMessage(otp, mobile, message, userName);
//					}
//				} else if (messageSetting == 1) {
//					sendAirtelMessage(otp, mobile, message, userName);
//				} else if (messageSetting == 2) {
//					sendMtalkzMessage(otp, mobile, message, userName);
//				} else {
//					Random random = new Random();
//					int randomNum = random.nextInt(1000);
//					if (randomNum % 2 == 0) {
//						sendAirtelMessage(otp, mobile, message, userName);
//					} else {
//						sendMtalkzMessage(otp, mobile, message, userName);
//					}
//				}
//			} else {
//				Random random = new Random();
//				int randomNum = random.nextInt(1000);
//				if (randomNum % 2 == 0) {
//					sendAirtelMessage(otp, mobile, message, userName);
//				} else {
//					sendMtalkzMessage(otp, mobile, message, userName);
//				}
//			}
//			return true;
//		} catch (Exception e) {
//			System.out.println("Send Mtalkz Message Failed");
//			Log.error(e);
//		}
//		return false;
//	}

//	/**
//	 * Method to send OTP
//	 * 
//	 * @param otp
//	 * @param mobile
//	 * @param userName
//	 * @return
//	 */
//	@SuppressWarnings("unchecked")
//	public void sendMtalkzMessage(String otp, String mobile, String message, String userName) {
//		ExecutorService pool = Executors.newSingleThreadExecutor();
//		pool.execute(new Runnable() {
//			@Override
//			public void run() {
//				try {
//					HttpURLConnection conn = null;
//					JSONObject json = new JSONObject();
//					json.put("apikey", props.getApiKey());
//					json.put("senderid", props.getSenderId());
//					json.put("number", mobile);
//					json.put("message", "Dear " + userName + ", " + otp + message);
//					URL url = new URL(props.getUrl());
//					conn = (HttpURLConnection) url.openConnection();
//					conn.setRequestMethod("POST");
//					conn.setRequestProperty("Content-Type", "application/json");
//					conn.setDoOutput(true);
//					try (OutputStream os = conn.getOutputStream()) {
//						byte[] input = json.toString().getBytes("utf-8");
//						os.write(input, 0, input.length);
//					}
//					if (conn.getResponseCode() != 200) {
//						throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
//					}
//					BufferedReader br1 = new BufferedReader(new InputStreamReader((conn.getInputStream())));
//					String output;
//					while ((output = br1.readLine()) != null) {
//						Object object = JSONValue.parse(output);
//					}
//				} catch (Exception e) {
//					System.out.println("Send Mtalkz Message Failed");
//					Log.error(e);
//				} finally {
//					pool.shutdown();
//				}
//			}
//		});
//	}

//	@SuppressWarnings("unchecked")
//	private void sendAirtelMessage(String otp, String mobile, String message, String userName) {
//		ExecutorService pool = Executors.newSingleThreadExecutor();
//		pool.execute(new Runnable() {
//			@Override
//			public void run() {
//				try {
//					System.out.println("Sending message by Airtel " + mobile);
//					HttpURLConnection conn = null;
//					JSONObject json = new JSONObject();
//					json.put("customerId", props.getAirtelCustId());
//					json.put("destinationAddress", mobile);
//					json.put("message", "Dear " + userName + ", " + otp + message);
//					json.put("sourceAddress", props.getAirtelSenderId());
//					json.put("messageType", props.getAirtelMsgType());
//					json.put("dltTemplateId", props.getAirtelDltId());
//					json.put("entityId", props.getAirtelEntityId());
//					json.put("otp", true);
//					URL url = new URL(props.getAirtelUrl());
//					conn = (HttpURLConnection) url.openConnection();
//					conn.setRequestMethod("POST");
//					conn.setRequestProperty("Content-Type", "application/json");
//					conn.setRequestProperty("Authorization",
//							"Basic QUxJQ0VfQkxVRV9ZNTRzWGY1em5pRXhLaDhvQW9SSzpJMVVUOU5MKiFZVnIkeDc2");
//					conn.setDoOutput(true);
//					try (OutputStream os = conn.getOutputStream()) {
//						byte[] input = json.toString().getBytes("utf-8");
//						os.write(input, 0, input.length);
//					}
//					if (conn.getResponseCode() != 200) {
//						throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
//					}
//					BufferedReader br1 = new BufferedReader(new InputStreamReader((conn.getInputStream())));
//					String output;
//					while ((output = br1.readLine()) != null) {
//						Object object = JSONValue.parse(output);
//					}
//				} catch (Exception e) {
//					System.out.println("Send Airtel Message Failed");
//					Log.error(e);
//				} finally {
//					pool.shutdown();
//				}
//			}
//		});
//
//	}
//
//	/**
//	 * 
//	 * Method to generate scanner
//	 * 
//	 * @author Dinesh Kumar
//	 *
//	 * @param userId
//	 */
//	public TotpDetailsEntity createScanner(String userId) {
//		TotpDetailsEntity entity = new TotpDetailsEntity();
//		try {
//			String secretKey = generatealpanumericNew(32).toUpperCase();
//			String barCodeUrl = getGoogleAuthenticatorBarCode(secretKey, userId, AppConstants.COMPANY_NAME);
//			String qrCodePath = filePropsConfig.getQrCodePath();
//			File qrCodeDirectory = new File(qrCodePath);
//			if (!qrCodeDirectory.exists()) {
//				qrCodeDirectory.mkdirs();
//			}
//			String filePath = qrCodePath + File.separator + secretKey + "_" + userId + ".png";
//			String qrCode = createQRCode(barCodeUrl, filePath, 400, 400);
//			if (StringUtil.isNotNullOrEmpty(qrCode)) {
//				entity.setCompanyName(AppConstants.COMPANY_NAME);
//				entity.setSecretKey(secretKey);
//				entity.setImg(qrCode);
//				entity.setUserId(userId);
//				entity.setCreatedBy(userId);
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//			Log.error(e.getMessage());
//		}
//		return entity;
//	}

//	public static String generatealpanumericNew(int size) {
//		String AlphaNumericString = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvxyz";
//		StringBuilder sb = new StringBuilder(size);
//		for (int i = 0; i < size; i++) {
//			int index = (int) (AlphaNumericString.length() * Math.random());
//			sb.append(AlphaNumericString.charAt(index));
//		}
//		String num = sb.toString();
//		return num;
//	}
//
//	private static String getGoogleAuthenticatorBarCode(String secretKey, String account, String issuer) {
//		try {
//			return "otpauth://totp/" + URLEncoder.encode(issuer + ":" + account, "UTF-8").replace("+", "%20")
//					+ "?secret=" + URLEncoder.encode(secretKey, "UTF-8").replace("+", "%20") + "&issuer="
//					+ URLEncoder.encode(issuer, "UTF-8").replace("+", "%20");
//		} catch (UnsupportedEncodingException e) {
//			throw new IllegalStateException(e);
//		}
//	}

//	private String createQRCode(String barCodeData, String filePath, int height, int width)
//			throws IOException, WriterException {
//		String base64EncodedImageBytes = "";
//		BitMatrix matrix = new MultiFormatWriter().encode(barCodeData, BarcodeFormat.QR_CODE, width, height);
//		try (FileOutputStream out = new FileOutputStream(filePath)) {
//			MatrixToImageWriter.writeToStream(matrix, "png", out);
//			Path pathToImage = Paths.get(filePath);
//			// 1. Convert image to an array of bytes
//			byte[] imageBytes = Files.readAllBytes(pathToImage);
//			// 2. Encode image bytes[] to Base64 encoded String
//			base64EncodedImageBytes = Base64.getEncoder().encodeToString(imageBytes);
//			base64EncodedImageBytes = "data:image/png;base64," + base64EncodedImageBytes;
//		}
//		return base64EncodedImageBytes;
//	}
}
