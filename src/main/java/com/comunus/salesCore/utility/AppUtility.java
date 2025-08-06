package com.comunus.salesCore.utility;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.util.StringUtils;

import com.comunus.salesCore.model.APIErrorModel;


/**
 * <p>
 * This static class will be used to have all utilities method required through
 * out the application.
 * 
 * @author pwc
 *
 */

public class AppUtility {

	public static final String DATETIME_YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
	public static final String DATETIME_DD_MM_YYYY = "dd-MM-yyyy";
	public static final String DATETIME_YYYY_MM_DD = "yyyy-MM-dd";
	private static final Random random = new Random();

	private AppUtility() {
	}

	public static StringBuilder getBuilderAndAppend(String dataToBeAppened) {
		return new StringBuilder(dataToBeAppened);

	}

	/**
	 * @param dateTimeInString in ISO format
	 * @param formatTochange
	 * @return convertedDate in String
	 */
	public static String convertDateFormat(String dateTimeInString, String formatTochange) {

		LocalDateTime date = LocalDateTime.parse(dateTimeInString, DateTimeFormatter.ISO_DATE_TIME);
		if (!StringUtils.hasText(dateTimeInString)) {
			formatTochange = "dd-M-yyyy HH:mm:ss";
		}
		return date.format(DateTimeFormatter.ofPattern(formatTochange));

	}

	/**
	 * @param date
	 * @param sourceFormat
	 * @param targetFormat
	 * @return formatted date
	 */
	public static String changeDateFormat(String date, String sourceFormat, String targetFormat) {

		return LocalDate.parse(date, DateTimeFormatter.ofPattern(sourceFormat))
				.format(DateTimeFormatter.ofPattern(targetFormat));

	}

	private static long get64LeastSignificantBits() {

		long random63BitLong = random.nextLong() & 0x3FFFFFFFFFFFFFFFL;
		long variant3BitFlag = 0x8000000000000000L;
		return random63BitLong + variant3BitFlag;
	}

	private static long get64MostSignificantBits() {
		LocalDateTime start = LocalDateTime.of(1582, 10, 15, 0, 0, 0);
		Duration duration = Duration.between(start, LocalDateTime.now());
		long seconds = duration.getSeconds();
		long nanos = duration.getNano();
		long timeForUuidIn100Nanos = seconds * 10000000 + nanos * 100;
		long least12SignificatBitOfTime = (timeForUuidIn100Nanos & 0x000000000000FFFFL) >> 4;
		long version = 1 << 12;
		return (timeForUuidIn100Nanos & 0xFFFFFFFFFFFF0000L) + version + least12SignificatBitOfTime;
	}

	/**
	 * <p>
	 * Method generate timebased UUID number.
	 * <p>
	 * 
	 * @return UUID
	 */
	public static String generateTimeBasedUUID() {
		return new UUID(get64MostSignificantBits(), get64LeastSignificantBits()).toString().replace("-", "");
	}

	/**
	 * <p>
	 * Utility Method is used to mask the whole string apart from last 4 characater.
	 * </p>
	 * 
	 * @param dataTobeMask
	 * @return Masked String
	 */
	public static String applyMasking(String dataTobeMask) {

		String pattern = "\\d(?=(?:\\D*\\d){4})";
		return Optional.ofNullable(dataTobeMask).orElse("").replaceAll(pattern, "*");
	}

	public static SimpleDateFormat getDateTimeFormatter(String formatter) {
		return new SimpleDateFormat(formatter);
	}

	/**
	 * <p>
	 * Getting apiError model objects.
	 * </p>
	 * 
	 * @param errorCode
	 * @param errorMsg
	 * @return APIErrorModel
	 */
	public static APIErrorModel getApiErrorModel(String errorCode, String errorMsg) {
		APIErrorModel error = new APIErrorModel();
		error.setErrorCode(errorCode);
		error.setErrorMessage(errorMsg);
		error.setTimestamp(LocalDateTime.now());
		return error;
	}
	
	public static String getHashString(String pData) throws NoSuchAlgorithmException{
    	return char2hex(MessageDigest.getInstance("SHA-256").digest(pData.getBytes(StandardCharsets.UTF_8)));
    }
    public static String getHashString(byte[] pData) throws NoSuchAlgorithmException{
    	return char2hex(MessageDigest.getInstance("SHA-256").digest(pData));
    }
    private static String char2hex(byte x) {
    	char[] arr = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f' };
    	char[] c = { arr[(x & 0xF0) >> 4], arr[x & 0x0F] };
    	return (new String(c));
    }
    private static String char2hex(byte[] raw) {
    	StringBuilder builder = new StringBuilder();
    	for (int i = 0; i < raw.length; i++){
    		builder.append(char2hex(raw[i]));
    	}
    	return (builder.toString());
    }

    public static boolean isValidDate(String inDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(DATETIME_YYYY_MM_DD);
        dateFormat.setLenient(false);
        try {
            dateFormat.parse(inDate.trim());
        } catch (ParseException pe) {
            return false;
        }
        return true;
    }

	public static boolean isNumberic(String s) {
		try {
			Long.parseLong(s);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	public static boolean isValidString(String s) {
		Pattern p = Pattern.compile("^[ A-Za-z0-9]+$");
    	Matcher m = p.matcher(s);    	
    	return m.matches();
	}

	public static boolean isValidEmail(String s) {
		String regex = "^(.+)@(.+)$";  
    	Pattern p = Pattern.compile(regex);
    	Matcher m = p.matcher(s);    	
    	return m.matches();

	}

}
