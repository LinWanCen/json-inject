package io.github.linwancen.plugin.inject;

import com.intellij.lang.Language;
import com.intellij.lang.injection.MultiHostInjector;
import com.intellij.lang.injection.MultiHostRegistrar;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.ElementManipulators;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiLanguageInjectionHost;
import com.intellij.psi.util.PsiTreeUtil;
import io.github.linwancen.plugin.inject.settings.AppSettingsState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.regex.Pattern;

public class RegexpInjector implements MultiHostInjector {

    /** Prevents recursive callback to this method when getReference() causes StackOverflowError */
    private static final ThreadLocal<Boolean> IN_INJECTION = new ThreadLocal<>();

    @Override
    public void getLanguagesToInject(@NotNull MultiHostRegistrar registrar, @NotNull PsiElement context) {
        PsiFile psiFile = context.getContainingFile();
        if (context instanceof PsiLanguageInjectionHost) {
            String fileLang = psiFile == null ? null : psiFile.getLanguage().getID();
            if (psiFile != null && !DumbService.isDumb(psiFile.getProject())
                    && !"kotlin".equals(fileLang)) {
                if (Boolean.TRUE.equals(IN_INJECTION.get())) {
                    return;
                }
                IN_INJECTION.set(Boolean.TRUE);
                try {
                    // reference invalid if injected
                    if (context.getReference() != null) {
                        return;
                    }
                } finally {
                    IN_INJECTION.remove();
                }
            }
            PsiLanguageInjectionHost host = (PsiLanguageInjectionHost) context;
            PsiElement parent = host.getParent();
            PsiLanguageInjectionHost[] hosts;
            if (parent != null && isMultiStr(parent)) {
                hosts = PsiTreeUtil.getChildrenOfType(parent, PsiLanguageInjectionHost.class);
            } else {
                hosts = new PsiLanguageInjectionHost[]{host};
            }
            if (hosts == null || hosts.length == 0) {
                return;
            }
            StringBuilder builder = new StringBuilder();
            TextRange[] textRanges = new TextRange[hosts.length];
            for (int i = 0; i < hosts.length; i++) {
                PsiLanguageInjectionHost child = hosts[i];
                TextRange valueTextRange = ElementManipulators.getValueTextRange(child);
                int startOffset = valueTextRange.getStartOffset();
                int endOffset = valueTextRange.getEndOffset();
                String value = child.getText().substring(startOffset, endOffset);
                textRanges[i] = valueTextRange;
                builder.append(value);
            }
            String text = builder.toString();
            Language language = null;
            String prefix = null;
            String suffix = null;
            for (@NotNull LangBean langBean : AppSettingsState.getInstance().langBeans) {
                if (!langBean.fileLang.isBlank() && !langBean.fileLang.equals(fileLang)) {
                    continue;
                }
                if (find(text, langBean.exclude1) == Boolean.TRUE) continue;
                if (find(text, langBean.exclude2) == Boolean.TRUE) continue;
                if (find(text, langBean.include1) == Boolean.FALSE) continue;
                if (find(text, langBean.include2) == Boolean.FALSE) continue;
                language = Language.findLanguageByID(langBean.id);
                prefix = langBean.prefix;
                suffix = langBean.suffix;
                break;
            }
            if (language == null) {
                return;
            }
            registrar.startInjecting(language);
            for (int i = 0; i < hosts.length; i++) {
                String p = (i == 0) ? prefix : null;
                String s = (i == hosts.length - 1) ? suffix : null;
                registrar.addPlace(p, s, hosts[i], textRanges[i]);
            }
            registrar.doneInjecting();
        }
    }

    @Nullable
    private static Boolean find(String text, @NotNull Pattern pattern) {
        if (pattern.pattern().isEmpty()) {
            return null;
        }
        return pattern.matcher(text).find();
    }

    public static boolean isMultiStr(PsiElement parent) {
        PsiElement[] children = parent.getChildren();
        for (PsiElement child : children) {
            if ("+".equals(child.getText())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public @NotNull List<? extends Class<? extends PsiElement>> elementsToInjectIn() {
        return List.of(PsiLanguageInjectionHost.class);
    }
}
