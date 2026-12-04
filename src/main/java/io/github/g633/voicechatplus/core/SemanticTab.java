package io.github.g633.voicechatplus.core;


/** Strict extraction of an explicit world field, not free-text world-name guessing. */
public final class SemanticTab {
    public static final String NO_FOOTER = BackendContextClassifier.digest("");
    private SemanticTab() {}

    public static boolean validLabel(String value) {
        return value != null && value.matches("[\\p{L}\\p{M}\\p{N}#_() -]{1,80}") &&
                value.equals(value.strip()) && !value.contains("  ") &&
                value.codePoints().anyMatch(Character::isLetter);
    }

    /** Accept exactly one dedicated Мир: or World: line. Preserve all world numbers. */
    public static String label(String header) {
        if (header == null || header.length() > 4096) return null;
        String found = null;
        for (String raw : header.split("\\R",-1)) {
            String line = raw.replaceAll("[\\p{Zs}\\t]+"," ").strip();
            boolean decorated = line.startsWith("·");
            if (decorated) line = line.substring(1).strip();
            if (!line.startsWith("Мир:") && !line.startsWith("World:")) continue;
            if (found != null) return null;
            if (decorated) {
                if (!line.endsWith("·")) return null;
                line = line.substring(0,line.length()-1).strip();
            }
            String value = line.substring(line.indexOf(':')+1).strip();
            if (!validLabel(value)) return null;
            found = value;
        }
        return found;
    }

    public static String labelDigest(String header) {
        String label = label(header);
        return label == null ? null : BackendContextClassifier.digest(label);
    }

    /** Retain endpoint, dimension, brand and abilities; disregard all footer data. */
    public static BackendContextClassifier.Signature signature(BackendContextClassifier.Signature base,String digest) {
        if (base == null || digest == null) return null;
        return new BackendContextClassifier.Signature(base.endpoint(),base.dimensionHash(),base.brandHash(),
                digest,NO_FOOTER,base.gameMode(),base.invulnerable(),base.mayFly(),base.instantBuild(),base.mayBuild());
    }
}
