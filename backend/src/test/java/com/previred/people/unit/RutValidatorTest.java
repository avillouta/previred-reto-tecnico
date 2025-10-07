package com.previred.people.unit;

import com.previred.people.web.validation.RutValidator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RutValidatorTest {
  @Test
  void validRut_ok() {
    RutValidator v = new RutValidator();
    assertTrue(v.isValid("12.345.678-5", null));
    assertTrue(v.isValid("12345678-5", null));
  }
  @Test
  void invalidRut_fail() {
    RutValidator v = new RutValidator();
    assertFalse(v.isValid("12345678-9", null));
    assertFalse(v.isValid("ABC", null));
  }
}
