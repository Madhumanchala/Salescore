package com.comunus.salesCore.config;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.spec.KeySpec;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.io.IOUtils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.comunus.salesCore.model.RequestWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
@SuppressWarnings("all")
public class Converter extends AbstractHttpMessageConverter<Object> {

	private static final Charset DEFAULT_CHARSET = Charset.forName(StandardCharsets.UTF_8.name());
	private static final int KEYSIZE = 256;
	private static final int ITERATIONCOUNT = 1000;
	private static final String SALT = "fa9b8ba73fe30d8dfcf4c59532148522";
	private static final String IV = "a715fed0af06cce82dcc1e69fc832cfe";
	private static final String PASSPHRASE = "thebestsecretkey";
	private static final String SECUREHEADERKEY = "securepayload";
			
	@Autowired
	private ObjectMapper objectMapper;
	
	
	public Converter() {
		super(MediaType.APPLICATION_JSON, new MediaType("application", "*+json", DEFAULT_CHARSET));
		}

	@Override
	protected boolean supports(Class<?> clazz) {
		return true;
	}

	@Override
	protected Object readInternal(Class<? extends Object> clazz, HttpInputMessage inputMessage)
			throws IOException, HttpMessageNotReadableException {
		HttpServletRequest httpRequest = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		if(httpRequest.getHeader(SECUREHEADERKEY) != null && "true".equalsIgnoreCase(httpRequest.getHeader(SECUREHEADERKEY))) {
//			System.out.println("read if"+inputMessage.getBody());
			RequestWrapper r = objectMapper.readValue(inputMessage.getBody(), RequestWrapper.class);
			log.info(r);
			return objectMapper.readValue(decrypt(r.getData()), clazz);
		} else {
			System.out.println("read else");
			return objectMapper.readValue(inputMessage.getBody(), clazz);
		}
	}

	@Override
	protected void writeInternal(Object o, HttpOutputMessage outputMessage)
			throws IOException, HttpMessageNotWritableException {
		HttpServletRequest httpRequest = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
		if(httpRequest.getHeader(SECUREHEADERKEY) != null && "true".equalsIgnoreCase(httpRequest.getHeader(SECUREHEADERKEY))) {
			{System.out.println("write if");
			outputMessage.getBody().write(encrypt(objectMapper.writeValueAsBytes(o)));
//			outputMessage.getBody().write(objectMapper.writeValueAsBytes(o));
			}
			
		} else {
			System.out.println("write else");
			outputMessage.getBody().write(objectMapper.writeValueAsBytes(o));
			
		}
	}

	private byte[] encrypt(byte[] bytesToEncrypt) {
		try {
			SecretKey key = generateKey(SALT, PASSPHRASE);
			byte[] encrypted = doFinal(Cipher.ENCRYPT_MODE, key, IV, bytesToEncrypt);
			String data = "{\"data\":\""+new String(Base64.getEncoder().encode(encrypted))+"\"}";
    		return data.getBytes();
		} catch (Exception e) {
			log.error("error in encrypt - "+e.getMessage());
		}
		return bytesToEncrypt;
	}

	private InputStream decrypt(String inputStream) {
		try {
			SecretKey key = generateKey(SALT, PASSPHRASE);
//			log.info(IOUtils.toString(inputStream, StandardCharsets.UTF_8));
			byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, IV,  Base64.getDecoder().decode(inputStream) );
			System.out.println("decrypt105"+new String(decrypted));
			return new ByteArrayInputStream(decrypted);
		} catch (Exception e) {
			log.error("error in decrypt - "+e.getMessage());
			e.printStackTrace();
		}
		return null;
	}

	public  SecretKey generateKey(String salt, String passphrase) {
		try {
			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			KeySpec spec = new PBEKeySpec(passphrase.toCharArray(), hex(salt), ITERATIONCOUNT, KEYSIZE);
			return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
		} catch (Exception e) {
			log.error("error in generateKey - "+e.getMessage());
		}
		return null;
	}
	
	public byte[] doFinal(int encryptMode, SecretKey key, String iv, byte[] bytes) {
		try {
			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
			cipher.init(encryptMode, key, new IvParameterSpec(hex(iv)));
			return cipher.doFinal(bytes);
		} catch (Exception e) {
			log.error("error in doFinal - "+e.getMessage());			
		}
		return new byte[0];
	}

	private byte[] hex(String str) {
		try {
			return Hex.decodeHex(str.toCharArray());
		} catch (DecoderException e) {
			log.error("error in doFinal - "+e.getMessage());	
		}
		return new byte[0];
	}
	
	public static void main(String[] args) {
		Converter c = new Converter();
		String s = "{\r\n"
				+ "  \"data\": \"string\"\r\n"
				+ "}";
		System.out.println(new String(c.encrypt(s.getBytes())));;
		System.out.println(c.decrypt(null));
	}

}
