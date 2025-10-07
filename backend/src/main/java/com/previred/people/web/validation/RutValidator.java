package com.previred.people.web.validation;

import java.util.regex.Pattern;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RutValidator implements ConstraintValidator<Rut, String> {

    private static final Pattern RUT_PATTERN = Pattern.compile("^[0-9]+-[0-9kK]$");

    @Override
    public boolean isValid(String rut, ConstraintValidatorContext context) {
        if (rut == null || rut.isBlank()) {
            return false;
        }

        String rutLimpio = rut.toUpperCase().replace(".", "").replace(" ", "");

        if (!RUT_PATTERN.matcher(rutLimpio).matches()) {
            return false;
        }

        String[] partesRut = rutLimpio.split("-");
        String rutBaseStr = partesRut[0];
        char dv = partesRut[1].charAt(0);
        
        int rutBase;
        try {
            rutBase = Integer.parseInt(rutBaseStr);
        } catch (NumberFormatException e) {
            return false; // Esto no debería ocurrir gracias al regex, pero es una buena práctica
        }

        int m = 0, s = 1;
        for (; rutBase != 0; rutBase /= 10) {
            s = (s + rutBase % 10 * (9 - m++ % 6)) % 11;
        }
        char dvCalculado = (char) (s != 0 ? s + 47 : 75);

        return dvCalculado == dv;
    }
}