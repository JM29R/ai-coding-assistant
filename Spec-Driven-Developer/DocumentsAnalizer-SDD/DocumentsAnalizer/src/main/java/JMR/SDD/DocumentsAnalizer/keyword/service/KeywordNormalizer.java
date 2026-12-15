package JMR.SDD.DocumentsAnalizer.keyword.service;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

@Component
public class KeywordNormalizer {

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}");
    private static final Pattern NON_LETTER_OR_DIGIT = Pattern.compile("[^\\p{L}\\p{N}]");

    public String normalize(String textoEnBruto) {
        if (textoEnBruto == null) {
            return "";
        }

        String enMinusculas = textoEnBruto.toLowerCase(Locale.ROOT);
        String descompuesto = Normalizer.normalize(enMinusculas, Normalizer.Form.NFD);
        String sinDiacriticos = DIACRITICS.matcher(descompuesto).replaceAll("");
        return NON_LETTER_OR_DIGIT.matcher(sinDiacriticos).replaceAll("");
    }
}
