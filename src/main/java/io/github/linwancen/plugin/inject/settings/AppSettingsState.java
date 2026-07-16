package io.github.linwancen.plugin.inject.settings;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.util.xmlb.XmlSerializerUtil;
import io.github.linwancen.plugin.inject.LangBean;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@State(
        name = "io.github.linwancen.plugin.inject.settings.AppSettingsState",
        storages = @Storage("JsonInjectGlobal.xml")
)
public class AppSettingsState implements PersistentStateComponent<AppSettingsState> {
    private static final Logger LOG = LoggerFactory.getLogger(AppSettingsState.class);

    public static final AppSettingsState DEFAULT_SETTING = new AppSettingsState();

    /**
     * langId1|langId2
     */
    @NotNull
    public transient Pattern editLangSkip = Pattern.compile("RegExp|MybatisOgnl|Param");

    /**
     * fileLang||lang||prefix||suffix||include1||include2||exclude1||exclude2
     */
    @NotNull
    public transient LangBean[] langBeans = Arrays.stream(new LangBean[]{
            LangBean.of("", "JSON5", "", "", "^[{][&\"'\\s\\\\]", "[}]$", "", ""),
            LangBean.of("", "JSON5", "", "", "^\\[[{\\s\\[\\\\]", "[\\s}\\]]]$", "", ""),
            LangBean.of("", "XML", "", "", "^<[a-zA-Z!?/]", "", "", ""),
            LangBean.of("", "JAVA", "/** @see ", " */", "^(?:com|org|io|cn)\\.", "", "", ""),
            LangBean.of("JSON", "Markdown", "", "", "\\\\[\"\\w\\\\]", "", "", ""),
            LangBean.of("JSON5", "Markdown", "", "", "\\\\[\"\\w\\\\]", "", "", ""),
    }).filter(Objects::nonNull).toArray(LangBean[]::new);

    public static final Pattern LINE_PATTERN = Pattern.compile("\n|\r|\r\n");
    public static final Pattern SPLIT_PATTERN = Pattern.compile("\\|\\|");

    @NotNull
    public String getLangBeans() {
        return Arrays.stream(langBeans)
                .map(LangBean::toString)
                .collect(Collectors.joining("\n"));
    }

    public void setLangBeans(@NotNull String s) {
        String[] split = LINE_PATTERN.split(s);
        this.langBeans = Arrays.stream(split)
                .map(it -> SPLIT_PATTERN.split(it, -1))
                .filter(it -> it.length == 8)
                .map(it -> LangBean.of(it[0], it[1], it[2], it[3], it[4], it[5], it[6], it[7]))
                .filter(Objects::nonNull)
                .toArray(LangBean[]::new);
        if (langBeans.length == 0) {
            this.langBeans = DEFAULT_SETTING.langBeans;
        }
    }


    @NotNull
    public String getEditLangSkip() {
        return editLangSkip.pattern();
    }

    public void setEditLangSkip(@NotNull String s) {
        if (s.isBlank()) {
            this.editLangSkip = DEFAULT_SETTING.editLangSkip;
        } else {
            try {
                this.editLangSkip = Pattern.compile(s);
            } catch (Exception e) {
                LOG.error("setEditLangSkip fail:", e);
            }
        }
    }

    @NotNull
    public static AppSettingsState getInstance() {
        AppSettingsState service = ApplicationManager.getApplication().getService(AppSettingsState.class);
        if (service == null) {
            return new AppSettingsState();
        }
        return service;
    }

    @Nullable
    @Override
    public AppSettingsState getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull AppSettingsState state) {
        XmlSerializerUtil.copyBean(state, this);
    }
}
