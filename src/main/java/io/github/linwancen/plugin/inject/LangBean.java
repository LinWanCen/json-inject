package io.github.linwancen.plugin.inject;

import org.intellij.lang.annotations.Language;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

public class LangBean {
    @NotNull
    public final String id;
    @NotNull
    public final Pattern pattern;
    @NotNull
    public final String prefix;
    @NotNull
    public final String suffix;

    private LangBean(@NotNull String id, @NotNull Pattern pattern, @NotNull String prefix, @NotNull String suffix) {
        this.id = id;
        this.pattern = pattern;
        this.prefix = prefix;
        this.suffix = suffix;
    }

    public static LangBean of(@NotNull String id,
                              @NotNull @Language("Regexp") String regexp,
                              @NotNull String prefix,
                              @NotNull String suffix) {
        if (id.isBlank() || regexp.isBlank()) {
            return null;
        }
        try {
            regexp = regexp.replace("\\n", "\n");
            regexp = regexp.replace("\\r", "\r");
            Pattern pattern = Pattern.compile(regexp);
            return new LangBean(id, pattern, prefix, suffix);
        } catch (Exception e) {
            return new LangBean(id, Pattern.compile(e.getClass().getSimpleName()), e.getMessage(), suffix);
        }
    }

    @Override
    public String toString() {
        String regexp = pattern.pattern().replace("\n", "\\n").replace("\r", "\\r");
        return id + "||" + regexp + "||" + prefix + "||" + suffix;
    }
}
