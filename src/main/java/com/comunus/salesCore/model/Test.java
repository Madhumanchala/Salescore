//package com.comunus.sales.config;
//import java.io.ByteArrayInputStream;
//import java.io.InputStream;
//import java.nio.charset.Charset;
//import java.nio.charset.StandardCharsets;
//import java.security.spec.KeySpec;
//import java.util.Base64;
//
//import javax.crypto.Cipher;
//import javax.crypto.SecretKey;
//import javax.crypto.SecretKeyFactory;
//import javax.crypto.spec.IvParameterSpec;
//import javax.crypto.spec.PBEKeySpec;
//import javax.crypto.spec.SecretKeySpec;
//import javax.servlet.http.HttpServletRequest;
//
//import org.apache.commons.codec.DecoderException;	
//import org.apache.commons.codec.binary.Hex;
//import org.apache.commons.io.IOUtils;
//import org.json.JSONObject;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpHeaders;
//import org.springframework.stereotype.Component;
//import org.springframework.web.reactive.function.client.ClientRequest;
//import org.springframework.web.reactive.function.client.ClientResponse;
//import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
//import org.springframework.web.reactive.function.client.WebClient;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import lombok.extern.log4j.Log4j2;
//import reactor.core.publisher.Mono;
//
//@Component
//@Log4j2
//public class WebClientConfig {
//
//    private final WebClient webClient;
//    
//    @Autowired
//    HttpServletRequest httpServletRequest;
//    
//    
//
//    
//	public WebClientConfig() {
//		super();
//		this.webClient = null;
//		
//		// TODO Auto-generated constructor stub
//	}
//
//	private static final Charset DEFAULT_CHARSET = Charset.forName(StandardCharsets.UTF_8.name());
//	private static final int KEYSIZE = 256;
//	private static final int ITERATIONCOUNT = 1000;
//	private static final String SALT = "fa9b8ba73fe30d8dfcf4c59532148522";
//	private static final String IV = "a715fed0af06cce82dcc1e69fc832cfe";
//	private static final String PASSPHRASE = "thebestsecretkey";
//	private static final String SECUREHEADERKEY = "securepayload";
//    
//    @Autowired
//    public WebClientConfig(WebClient.Builder webClientBuilder) {
//        this.webClient = webClientBuilder.filter(ExchangeFilterFunction.ofRequestProcessor(this::encryptRequest))
//                .filter(ExchangeFilterFunction.ofResponseProcessor(this::decryptResponse))
//                .build();;
//    }
//    
//    
//
//	public Mono<WebClientResponse> get(String uri) {
//        return webClient.get()
//                .uri(uri)
//                .exchangeToMono(this::handleResponse);
//    }
//
//    
//    private Mono<ClientRequest> encryptRequest(ClientRequest request) {
//        // Encrypt the request here if needed
//        return Mono.just(request);
//    }
//
//    private Mono<ClientResponse> decryptResponse(ClientResponse response) {
//        // Decrypt the response here if needed
//        return Mono.just(response);
//    }
//    public Mono<WebClientResponse> post(String uri, Object body) throws JsonProcessingException {
//    	
////    	body = encrypt(new ObjectMapper().writeValueAsString(body).getBytes());
//    	log.info(body);
//    	HttpHeaders headers = new HttpHeaders();
//    	headers.add("domainName", httpServletRequest.getHeader("host").split(":")[0]);
//		headers.add("Authorization", (String) httpServletRequest.getSession().getAttribute("token"));
//		log.info("TOKENNNNNNNNNNNNN HERE "+(String) httpServletRequest.getSession().getAttribute("token"));
//		headers.add("securepayload", "true");
//		
//		RequestWrapper r = new RequestWrapper(encrypt(new ObjectMapper().writeValueAsString(body).getBytes()));
//		log.info(r);
//		Mono<WebClientResponse> re =webClient.post()
//                .uri(uri)	
//                .headers(h -> h.addAll(headers))
//                .body(Mono.just(r), Object.class)
//                .exchangeToMono(this::handleResponse); 
//		
//		
//        return re;
//    }
//    
//    private Mono<WebClientResponse> handleResponse(ClientResponse clientResponse) {
//        if (clientResponse.statusCode().is4xxClientError() || clientResponse.statusCode().is5xxServerError()) {
//            return clientResponse.bodyToMono(String.class)
//                    .flatMap(body -> Mono.just(new WebClientResponse(clientResponse.statusCode().value(), body)));
//        } else {
//        	
//        	log.info(clientResponse.toEntity(String.class));
//            return clientResponse.toEntity(String.class)
//            		.flatMap(entity -> Mono.just(new WebClientResponse(clientResponse.statusCode().value(),decrypt(new JSONObject(entity.getBody()).getString("data")))));
////                    .flatMap(entity -> Mono.just(new WebClientResponse(clientResponse.statusCode().value(),decrypt(entity.getBody()))));
//        }
//    }
//    
//    
//    private String encrypt(byte[] bytesToEncrypt) {
//		try {
//			SecretKey key = generateKey(SALT, PASSPHRASE);
//			byte[] encrypted = doFinal(Cipher.ENCRYPT_MODE, key, IV, bytesToEncrypt);
////			String data = "{\"data\":\""+new String(Base64.getEncoder().encode(encrypted))+"\"}";
//			String data = new String(Base64.getEncoder().encode(encrypted));
//    		return data;
//		} catch (Exception e) {
//			log.error("error in encrypt - "+e.getMessage());
//		}
//		return null;
//	}
//
//	private String decrypt(String input) {
//		try {
//			SecretKey key = generateKey(SALT, PASSPHRASE);
//			byte[] decrypted = doFinal(Cipher.DECRYPT_MODE, key, IV,  Base64.getDecoder().decode(input) );
//			System.out.println("decrypt105");
//			return new String(decrypted);
//		} catch (Exception e) {
//			log.error("error in decrypt - "+e.getMessage());
//		}
//		return input;
//	}
//
//	public  SecretKey generateKey(String salt, String passphrase) {
//		try {
//			SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
//			KeySpec spec = new PBEKeySpec(passphrase.toCharArray(), hex(salt), ITERATIONCOUNT, KEYSIZE);
//			return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
//		} catch (Exception e) {
//			log.error("error in generateKey - "+e.getMessage());
//		}
//		return null;
//	}
//	
//	public byte[] doFinal(int encryptMode, SecretKey key, String iv, byte[] bytes) {
//		try {
//			Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
//			cipher.init(encryptMode, key, new IvParameterSpec(hex(iv)));
//			return cipher.doFinal(bytes);
//		} catch (Exception e) {
//			log.error("error in doFinal - "+e.getMessage());			
//		}
//		return new byte[0];
//	}
//
//	private byte[] hex(String str) {
//		try {
//			return Hex.decodeHex(str.toCharArray());
//		} catch (DecoderException e) {
//			log.error("error in doFinal - "+e.getMessage());	
//		}
//		return new byte[0];
//	}
//	
//	public static void main(String[] args) {
//		WebClientConfig web=new WebClientConfig();
//		System.out.println(web.decrypt("jeDJV0l8n/XgxkpmojFpqJjMx8rjjkwaN3I55QqREVFTMh+Qv5FaujCiJGg07YcgouqnDdvjOaPGwGswQdbfT9sr5YA1Zm53fkoAJHS8OfH6maIWYjSLr1CHHfCN87GKep99SJglI3FSw4rjtq3qGT4fhJv0I0gkUMf/j4u6iQI="));
//		
//	}
//
//   
//	
//}
