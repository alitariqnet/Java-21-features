package com.aliware.Java_21_features;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.crypto.DecapsulateException;
import javax.crypto.KEM;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

@SpringBootApplication
public class Java21FeaturesApplication {

	public static void main(String[] args) {
		SpringApplication.run(Java21FeaturesApplication.class, args);
		System.out.println("My app is running...");

		ForeignFunctionAndMemoryAPITest.main();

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

	class ForeignFunctionAndMemoryAPITest{
		public static void main() throws Throwable {
			try (final var arena = Arena.ofConfined()) {

				final var linker = Linker.nativeLinker();

				final var symbolLookup = linker.defaultLookup();

				// Create a memory segment for the atoi function here
				// Use the find method on the symbolLookup object to find the atoi function
				final var memorySegment = symbolLookup.find("atoi").orElseThrow();

				final var functionDescriptor =
						FunctionDescriptor.of(JAVA_LONG, ADDRESS);

				final var methodHandle = linker.downcallHandle(memorySegment, functionDescriptor);

				final var segmentAllocator = arena.allocateFrom("25");

				final var result = (long) methodHandle.invokeExact(segmentAllocator);

				System.out.println("Object value " + result);
				System.out.println("Object type: " + ((Object)result).getClass().getSimpleName());

			}

		}
	}


	public class ExampleRunnable implements Runnable {

		private Long userId;

		private static ScopedValue<Long> context
				= ScopedValue.newInstance();

		public ExampleRunnable(Long userId) {
			this.userId = userId;
		}

		@Override
		public void run() {
			ScopedValue.where(context, userId).run(
					() -> System.out.println("Thread: " + Thread.currentThread().getName()
							+ " User ID: " + context.get()));
		}

	}

}
