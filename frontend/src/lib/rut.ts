export const rutValidator = (rut: string): boolean => {
    if (!rut) return false;
    // Limpieza: elimina puntos y guiones, convierte a mayúsculas
    const clean = rut.replace(/\./g, '').replace(/-/g, '').toUpperCase();
    
    // Verifica formato básico (cuerpo numérico + dígito verificador)
    if (!/^[0-9]+[0-9K]$/.test(clean)) return false;

    const body = clean.slice(0, -1);
    const dv = clean.slice(-1);

    let sum = 0;
    let multiplier = 2;
    for (let i = body.length - 1; i >= 0; i--) {
        sum += parseInt(body.charAt(i), 10) * multiplier;
        multiplier = multiplier === 7 ? 2 : multiplier + 1;
    }

    const expected = 11 - (sum % 11);
    const dvExpected = expected === 11 ? '0' : expected === 10 ? 'K' : String(expected);
    
    // Compara el dígito verificador calculado con el proporcionado
    return dv === dvExpected;
};