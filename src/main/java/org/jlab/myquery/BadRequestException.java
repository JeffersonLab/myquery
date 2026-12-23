package org.jlab.myquery;

/** A problem with the request itself, whose message is written for the user. */
public class BadRequestException extends Exception {

  public BadRequestException(String message) {
    super(message);
  }

  public BadRequestException(String message, Throwable cause) {
    super(message, cause);
  }
}
