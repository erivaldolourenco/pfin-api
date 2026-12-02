package br.com.pfin.pfin_api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootVersion;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

import java.net.InetAddress;
import java.net.UnknownHostException;

@ConfigurationPropertiesScan
@SpringBootApplication
public class PfinApiApplication {

	private static final Logger log = LoggerFactory.getLogger(PfinApiApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(PfinApiApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onApplicationReady(ApplicationReadyEvent event) {
		Environment env = event.getApplicationContext().getEnvironment();

		String applicationName = env.getProperty("spring.application.name", "pfin-api");
		String springVersion = SpringBootVersion.getVersion();
		String javaVersion = Runtime.version().toString();
		String serverPort = env.getProperty("server.port", "8080");
		String contextPath = env.getProperty("server.servlet.context-path", "");
		String protocol = env.getProperty("server.ssl.key-store") != null ? "https" : "http";
		String database = env.getProperty("spring.datasource.url", "-");
		String hostAddress = "localhost";

		try {
			hostAddress = InetAddress.getLocalHost().getHostAddress();
		} catch (UnknownHostException e) {
			log.warn("Endereço host externo não encontrado.");
		}

		log.info("""

			----------------------------------------------------------
			\tApplication '{}' is running!
			\tSpring Boot Version: v{}
			\tJava Version:        {}

			\tAccess URLs:
			\tLocal:      {}://localhost:{}{}
			\tExternal:   {}://{}:{}{}
			\tProfile(s): {}
			\tDatabase:   {}
			----------------------------------------------------------
			""",
				applicationName,
				springVersion,
				javaVersion,
				protocol, serverPort, contextPath,
				protocol, hostAddress, serverPort, contextPath,
				env.getActiveProfiles().length == 0 ? "default" : String.join(", ", env.getActiveProfiles()),
				database
		);
	}

}
