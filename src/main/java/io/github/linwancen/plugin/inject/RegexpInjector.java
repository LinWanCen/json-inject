package io.github.linwancen.plugin.inject;

import com.intellij.lang.Language;
import com.intellij.lang.injection.MultiHostInjector;
import com.intellij.lang.injection.MultiHostRegistrar;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.ElementManipulators;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiLanguageInjectionHost;
import io.github.linwancen.plugin.inject.settings.AppSettingsState;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Matcher;

public class RegexpInjector implements MultiHostInjector {
    @Override
    public void getLanguagesToInject(@NotNull MultiHostRegistrar registrar, @NotNull PsiElement context) {
        if (context instanceof PsiLanguageInjectionHost) {
            PsiLanguageInjectionHost host = (PsiLanguageInjectionHost) context;
            TextRange valueTextRange = ElementManipulators.getValueTextRange(host);
            String value = host.getText().substring(valueTextRange.getStartOffset(), valueTextRange.getEndOffset());
            Language language = null;
            String prefix = null;
            String suffix = null;
            for (@NotNull LangBean langBean : AppSettingsState.getInstance().langBeans) {
                Matcher m = langBean.pattern.matcher(value);
                if (m.find()) {
                    language = Language.findLanguageByID(langBean.id);
                    prefix = langBean.prefix;
                    suffix = langBean.suffix;
                    break;
                }
            }
            if (language == null) {
                return;
            }
            registrar.startInjecting(language)
                    .addPlace(prefix, suffix, host, valueTextRange)
                    .doneInjecting();
        }
    }

    @Override
    public @NotNull List<? extends Class<? extends PsiElement>> elementsToInjectIn() {
        return List.of(PsiLanguageInjectionHost.class);
    }
}
