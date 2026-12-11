package com.aliware.Java_21_features;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.crypto.DecapsulateException;
import javax.crypto.KEM;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;

@SpringBootApplication
public class Java21FeaturesApplication {

	public static void main(String[] args) {
		SpringApplication.run(Java21FeaturesApplication.class, args);
		System.out.println("My app is running...");



	}

	public class Receiver {

		byte[] getKey(KEM.Encapsulated encapsulated, PrivateKey privateKey) throws NoSuchAlgorithmException, InvalidKeyException, DecapsulateException {
			// Create a new instance of the KEM with the algorithm name "DHKEM"
			final var receiversKem = KEM.getInstance("DHKEM");
			// Create a new Decapsulator using the private key
			final var receiver = receiversKem.newDecapsulator(privateKey);
			// Decapsulate the encapsulated key
			final var receivedSecretKey = receiver.decapsulate(encapsulated.encapsulation());
			// Return the encoded secret key
			return receivedSecretKey.getEncoded();
		}

	}

}
