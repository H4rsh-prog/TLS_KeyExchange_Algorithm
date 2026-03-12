package com.handshake.client.controller;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.DependsOn;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.handshake.client.dto.PublicKey_Repository;
import com.handshake.client.model.PayloadObject;
import com.handshake.client.model.PrimeAndGenerator;
import com.handshake.client.model.PublicKey_Entity;

import jakarta.servlet.http.HttpServletRequest;


@RestController
@DependsOn("preloadEnvConfig")
public class Controller {

	@Value("${tls.key.prime}")
	private BigInteger prime;
	@Value("${tls.key.generator}")
	private BigInteger generator;
	@Value("${tls.key.privateKey}")
	private BigInteger privateKey;
	@Value("${spring.application.name}")
	private String clientId;
	@Autowired
	private PublicKey_Repository publicKeyRepo;
	@Autowired
	private ObjectMapper mapper;
	@Autowired
	private RestTemplate restTemplate;

	@GetMapping("/")
	public PrimeAndGenerator getPrimeAndGenerator() {
		return new PrimeAndGenerator(this.prime, this.generator);
	}
	@GetMapping("/public")
	public ResponseEntity<?> generatePublicKey() {
		return ResponseEntity.ok(this.publicKeyRepo.findById(this.clientId));
	}
	@PostMapping("/receive")
	public String receivePayload(@RequestBody PayloadObject encryptedPayload, @RequestParam("sender") String sender_client_id) throws StreamReadException, DatabindException, JsonProcessingException, IOException {
		Optional<PublicKey_Entity> entity =this.publicKeyRepo.findById(sender_client_id);
		if(entity.isEmpty()) return "NO PUBLIC KEY MAPPED TO THE CLIENT ID";
		BigInteger publicKey = entity.get().getPublic_key();
		BigInteger symKey = publicKey.modPow(this.privateKey, this.prime);
		System.out.println("SYM KEY = "+symKey);
		byte[] payloadByteArr = encryptedPayload.getPayload();
		int xorMask = symKey.intValue() & 0xFF;
		for(int i=0;i<payloadByteArr.length;i++) {
			payloadByteArr[i] = Integer.valueOf(Byte.valueOf(payloadByteArr[i]).intValue() ^ xorMask).byteValue();
		}
		System.out.println("\nRECEIVED PAYLOAD\nDECRYPTED OBJECT = "+this.mapper.writeValueAsString(this.mapper.readValue(payloadByteArr, Object.class)));
		System.out.println();
		return "RECEIVED SUCCESSFULLY";
	}
	@PostMapping("/send")
	public ResponseEntity<?> sendPayload(@RequestBody Object payload, @RequestParam("receiver") String receiver_client_id, HttpServletRequest request) throws JsonProcessingException {
		Optional<PublicKey_Entity> entity =this.publicKeyRepo.findById(receiver_client_id);
		if(entity.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body("NO PUBLIC KEY MAPPED TO THE CLIENT ID");
		BigInteger publicKey = entity.get().getPublic_key();
		BigInteger symKey = publicKey.modPow(this.privateKey, this.prime);
		System.out.println("SYM KEY = "+symKey);
		byte[] payloadByteArr = this.mapper.writeValueAsBytes(payload);
		int xorMask = symKey.intValue() & 0xFF; //ANDing the signed integer value with 0xFF to get the last unsigned 8 bits
		for(int i=0;i<payloadByteArr.length;i++) {
			payloadByteArr[i] = Integer.valueOf(Byte.valueOf(payloadByteArr[i]).intValue() ^ xorMask).byteValue();
		}
		System.out.println("\nSENDING THE FOLLOWING PAYLOAD TO CLIENT ID ["+receiver_client_id+"] : \n"+new PayloadObject(payloadByteArr));
		System.out.println();
		return ResponseEntity.ok(this.restTemplate.postForObject("http://"+receiver_client_id+"/client/receive?sender="+this.clientId, new PayloadObject(payloadByteArr), String.class));
	}
}
