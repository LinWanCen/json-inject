package io.github.linwancen.plugin.inject;

import org.intellij.lang.annotations.Language;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

public class LangBean {
    @NotNull
    public final String fileLang;
    @NotNull
    public final String id;
    @NotNull
    public final String prefix;
    @NotNull
    public final String suffix;
    @NotNull
    public final Pattern include1;
    @NotNull
    public final Pattern include2;
    @NotNull
    public final Pattern exclude1;
    @NotNull
    public final Pattern exclude2;


    private LangBean(@NotNull String fileLang, @NotNull String id, @NotNull String prefix, @NotNull String suffix,
                     @NotNull Pattern include1, @NotNull Pattern include2,
                     @NotNull Pattern exclude1, @NotNull Pattern exclude2) {
        this.fileLang = fileLang;
        this.id = id;
        this.prefix = prefix;
        this.suffix = suffix;
        this.include1 = include1;
        this.include2 = include2;
        this.exclude1 = exclude1;
        this.exclude2 = exclude2;
    }

    public static LangBean of(@NotNull String fileLang,
                              @NotNull String id,
                              @NotNull String prefix,
                              @NotNull String suffix,
                              @NotNull @Language("Regexp") String includeRegexp1,
                              @NotNull @Language("Regexp") String includeRegexp2,
                              @NotNull @Language("Regexp") String excludeRegexp1,
                              @NotNull @Language("Regexp") String excludeRegexp2
    ) {
        if (id.isBlank() || includeRegexp1.isBlank()) {
            return null;
        }
        try {
            Pattern pattern = toPattern(includeRegexp1);
            Pattern pattern2 = toPattern(includeRegexp2);
            Pattern excludePattern1 = toPattern(excludeRegexp1);
            Pattern excludePattern2 = toPattern(excludeRegexp2);
            return new LangBean(fileLang, id, prefix, suffix, pattern, pattern2, excludePattern1, excludePattern2);
        } catch (Exception e) {
            return new LangBean(fileLang, id, e.getMessage(), suffix, Pattern.compile(e.getClass().getSimpleName()),
                    Pattern.compile(""), Pattern.compile(""), Pattern.compile(""));
        }
    }

    @NotNull
    private static Pattern toPattern(@Language("Regexp") @NotNull String regexp) {
        regexp = regexp.replace("\\n", "\n");
        regexp = regexp.replace("\\r", "\r");
        return Pattern.compile(regexp);
    }

    @Override
    public String toString() {
        String regexp1 = include1.pattern().replace("\n", "\\n").replace("\r", "\\r");
        String regexp2 = include2.pattern().replace("\n", "\\n").replace("\r", "\\r");
        String regexp3 = exclude1.pattern().replace("\n", "\\n").replace("\r", "\\r");
        String regexp4 = exclude2.pattern().replace("\n", "\\n").replace("\r", "\\r");
        return fileLang + "||" + id + "||" + prefix + "||" + suffix + "||" +
                regexp1 + "||" + regexp2 + "||" + regexp3 + "||" + regexp4;
    }
}
