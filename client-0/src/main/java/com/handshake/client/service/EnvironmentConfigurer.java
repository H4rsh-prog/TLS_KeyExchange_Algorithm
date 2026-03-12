package com.handshake.client.service;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.Properties;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertiesPropertySource;

import com.handshake.client.dto.PublicKey_Repository;
import com.handshake.client.model.PublicKey_Entity;

import jakarta.annotation.PostConstruct;

@Configuration
public class EnvironmentConfigurer {
	
	@Autowired
	private ConfigurableEnvironment environment;
	@Autowired
	private PublicKey_Repository repo;
	@Value("${tls.key.prime}")
	private BigInteger prime;
	@Value("${tls.key.generator}")
	private BigInteger generator;
	@Value("${spring.application.name}")
	private String clientId;
	
	public void changeProperty(String key, String value) {
		MutablePropertySources propertySources = this.environment.getPropertySources();
		Properties props = new Properties();
		props.put(key, value);
		PropertiesPropertySource propertySource = new PropertiesPropertySource("TLSDynamicProps", props);
		propertySources.addFirst(propertySource);
	}
	
	@PostConstruct
	private void initKeys() {
		BigInteger privateKey = new BigInteger(String.valueOf(new SecureRandom().nextInt(100000, Integer.MAX_VALUE)));
		this.changeProperty("tls.key.privateKey", String.valueOf(privateKey));
		System.out.println("private key generated and saved in enviroment");
		BigInteger publicKey = this.generator.modPow(privateKey, this.prime);
		System.out.println("derived public key : "+publicKey);
		System.out.println("shared public key entity to public domain"+this.repo.save(new PublicKey_Entity(this.clientId, publicKey)));
	}
	
	@Bean
	String preloadEnvConfig() {
		return "Loaded";
	}
}
