package com.handshake.client.model;

import java.math.BigInteger;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PublicKey_Entity {
	@Id
	@JsonProperty("client_id")
	private String clientId;
	@JsonProperty("public_key")
	private BigInteger public_key;
}
