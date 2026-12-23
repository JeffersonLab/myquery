package org.jlab.myquery;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import jakarta.json.Json;
import jakarta.json.JsonReader;
import java.io.IOException;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.Test;

/** The JSONP callback check and error reports that every end point shares. */
public class CallbackAndErrorTest {

  private static final String[] QUERIES = {
    "channel?m=docker&q=channel1",
    "point?m=docker&c=channel1&t=2019-08-13",
    "interval?m=docker&c=channel1&b=2019-08-12&e=2019-08-12T00:01:00",
    "mysampler?m=docker&c=channel1&b=2019-08-12&n=2&s=1000",
    "mystats?m=docker&c=channel1&b=2019-08-12&e=2019-08-12T00:01:00"
  };

  private static HttpResponse<String> get(String query) throws IOException, InterruptedException {
    return HttpClient.newHttpClient()
        .send(
            HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:8080/myquery/" + query))
                .build(),
            HttpResponse.BodyHandlers.ofString());
  }

  private static String getError(HttpResponse<String> response) {
    try (JsonReader reader = Json.createReader(new StringReader(response.body()))) {
      return reader.readObject().getString("error");
    }
  }

  @Test
  public void wrapsTheResponseInAValidCallback() throws IOException, InterruptedException {
    for (String query : QUERIES) {
      HttpResponse<String> response = get(query + "&jsonp=app.load");
      assertEquals(query, 200, response.statusCode());
      assertTrue(query, response.body().startsWith("app.load("));
      assertTrue(query, response.body().endsWith(");"));
    }
  }

  @Test
  public void refusesAnInvalidCallback() throws IOException, InterruptedException {
    for (String query : QUERIES) {
      HttpResponse<String> response = get(query + "&jsonp=a%3Cb%3E");
      assertEquals(query, 400, response.statusCode());
      assertTrue(
          query,
          response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
      assertEquals(query, ResponseUtil.INVALID_CALLBACK_ERROR, getError(response));
    }
  }

  @Test
  public void reportsAProblemWithTheRequestAsJson() throws IOException, InterruptedException {
    HttpResponse<String> response = get("mysampler?m=docker&c=channel1&b=2019-08-12&n=%22&s=1000");
    assertEquals(400, response.statusCode());
    assertEquals("Error parsing number of samples (n): '\"'", getError(response));
  }
}
