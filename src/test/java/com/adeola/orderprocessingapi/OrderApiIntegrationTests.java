package com.adeola.orderprocessingapi;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderApiIntegrationTests {

	private final HttpClient httpClient = HttpClient.newHttpClient();

	@Value("${local.server.port}")
	private int port;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void supportsCreateReadProcessWorkflow() throws Exception {
		String requestBody = """
				{
				  "customerName": "Adeola",
				  "productName": "Laptop",
				  "quantity": 2,
				  "price": 999.99
				}
				""";

		HttpResponse<String> created = send(request("/api/orders")
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(requestBody)));

		assertThat(created.statusCode()).isEqualTo(201);

		JsonNode createdJson = objectMapper.readTree(created.body());
		long orderId = createdJson.get("id").asLong();

		assertThat(createdJson.get("status").asText()).isEqualTo("PENDING");
		assertThat(createdJson.get("customerName").asText()).isEqualTo("Adeola");

		HttpResponse<String> retrieved = send(request("/api/orders/" + orderId).GET());
		assertThat(retrieved.statusCode()).isEqualTo(200);

		HttpResponse<String> processed = send(request("/api/orders/" + orderId + "/process")
				.PUT(HttpRequest.BodyPublishers.noBody()));

		assertThat(processed.statusCode()).isEqualTo(200);
		assertThat(objectMapper.readTree(processed.body()).get("status").asText()).isEqualTo("PROCESSED");
	}

	@Test
	void returnsValidationErrorsForBadCreateRequest() throws Exception {
		String requestBody = """
				{
				  "customerName": "",
				  "productName": "Laptop",
				  "quantity": 0,
				  "price": -5
				}
				""";

		HttpResponse<String> response = send(request("/api/orders")
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(requestBody)));

		JsonNode errorJson = objectMapper.readTree(response.body());

		assertThat(response.statusCode()).isEqualTo(400);
		assertThat(errorJson.get("message").asText()).isEqualTo("Validation failed");
		assertThat(errorJson.get("fieldErrors")).isNotEmpty();
	}

	private HttpRequest.Builder request(String path) {
		return HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
	}

	private HttpResponse<String> send(HttpRequest.Builder requestBuilder) throws Exception {
		return httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
	}
}
