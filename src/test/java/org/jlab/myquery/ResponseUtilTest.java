package org.jlab.myquery;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import org.junit.Assert;
import org.junit.Test;

public class ResponseUtilTest {

  @Test
  public void acceptsFunctionNames() {
    for (String name :
        new String[] {
          null, "callback", "_cb", "$", "jQuery360012_1755", "app.data.load", "callbacks[0].done"
        }) {
      assertTrue(name, ResponseUtil.isValidCallback(name));
    }
  }

  @Test
  public void rejectsAnythingElse() {
    for (String name :
        new String[] {
          "",
          " ",
          "1cb",
          "cb()",
          "cb;x",
          "cb x",
          "cb\n",
          "a..b",
          "a.",
          "a[b]",
          "a['b']",
          "<b>",
          "x=1,cb",
          "a".repeat(201)
        }) {
      assertFalse(name, ResponseUtil.isValidCallback(name));
    }
  }

  @Test
  public void reportsProblemsWithTheRequest() {
    assertEquals(
        "Channel (c) is required",
        ResponseUtil.getErrorReason(new BadRequestException("Channel (c) is required")));
    assertEquals(
        "Unrecognized deployment - x",
        ResponseUtil.getErrorReason(new IllegalArgumentException("Unrecognized deployment - x")));

    DateTimeParseException ex =
        Assert.assertThrows(DateTimeParseException.class, () -> LocalDateTime.parse("nope"));
    assertTrue(ResponseUtil.getErrorReason(ex).contains("nope"));
  }

  @Test
  public void hidesOtherErrors() {
    assertEquals(
        ResponseUtil.GENERIC_ERROR,
        ResponseUtil.getErrorReason(new SQLException("Connection to db.example refused")));
    assertEquals(
        ResponseUtil.GENERIC_ERROR,
        ResponseUtil.getErrorReason(new NullPointerException("internal field")));
    assertEquals(
        ResponseUtil.GENERIC_ERROR, ResponseUtil.getErrorReason(new IllegalArgumentException()));
  }
}
