package org.jlab.myquery;

import jakarta.json.Json;
import jakarta.json.stream.JsonGenerator;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.DateTimeException;
import java.util.regex.Pattern;

/** What the controllers share in checking a JSONP callback name and reporting errors. */
public final class ResponseUtil {

  /** The error reported when the reason isn't one to show the user. The log has the details. */
  public static final String GENERIC_ERROR = "Unable to service request";

  public static final String INVALID_CALLBACK_ERROR =
      "Callback (jsonp) must be a JavaScript function name";

  // A function's name, or a path to it such as app.callbacks[0]
  private static final Pattern CALLBACK_PATTERN =
      Pattern.compile("[A-Za-z_$][\\w$]*(?:\\.[A-Za-z_$][\\w$]*|\\[\\d+])*");

  private static final int CALLBACK_MAX_LENGTH = 200;

  private ResponseUtil() {}

  /**
   * Check the name of a JSONP callback, which goes into the response as script.
   *
   * @param callback The jsonp parameter, or null if the request has none
   * @return true if there is no callback, or its name is a JavaScript function's
   */
  public static boolean isValidCallback(String callback) {
    return callback == null
        || (callback.length() <= CALLBACK_MAX_LENGTH
            && CALLBACK_PATTERN.matcher(callback).matches());
  }

  /**
   * Respond that the JSONP callback's name is invalid, as plain JSON.
   *
   * @param response The response, with nothing written to it yet
   * @throws IOException If unable to write the response
   */
  public static void writeInvalidCallback(HttpServletResponse response) throws IOException {
    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
    response.setContentType("application/json");
    try (JsonGenerator gen = Json.createGenerator(response.getOutputStream())) {
      gen.writeStartObject().write("error", INVALID_CALLBACK_ERROR).writeEnd();
    }
  }

  /**
   * The reason to give the user for an exception: its message if it is about the request's
   * parameters, or else a generic one, since others can hold internal details, such as a database
   * error's.
   *
   * @param ex The exception
   * @return The reason, never null
   */
  public static String getErrorReason(Exception ex) {
    boolean aboutRequest =
        ex instanceof BadRequestException
            || ex instanceof IllegalArgumentException
            || ex instanceof UnsupportedOperationException
            || ex instanceof DateTimeException;

    return aboutRequest && ex.getMessage() != null ? ex.getMessage() : GENERIC_ERROR;
  }
}
