package io.github.linwancen.plugin.inject;

import com.intellij.codeInsight.daemon.GutterIconNavigationHandler;
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo;
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerProvider;
import com.intellij.codeInsight.intention.impl.QuickEditAction;
import com.intellij.icons.AllIcons;
import com.intellij.ide.DataManager;
import com.intellij.lang.injection.InjectedLanguageManager;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.actionSystem.DataKey;
import com.intellij.openapi.actionSystem.LangDataKeys;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.markup.GutterIconRenderer;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Pair;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiLanguageInjectionHost;
import com.intellij.util.IncorrectOperationException;
import io.github.linwancen.plugin.inject.settings.AppSettingsState;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.List;
import java.util.regex.Pattern;

public class EditInjector extends RelatedItemLineMarkerProvider {
    private static final Logger LOG = LoggerFactory.getLogger(EditInjector.class);

    private static final QuickEditAction quickEditAction = new QuickEditAction();

    @Override
    protected void collectNavigationMarkers(@NotNull PsiElement element, @NotNull Collection<?
            super RelatedItemLineMarkerInfo> result) {
        if (!(element instanceof PsiLanguageInjectionHost)) {
            return;
        }
        PsiFile psiFile = element.getContainingFile();
        PsiLanguageInjectionHost host = (PsiLanguageInjectionHost) element;
        Project project = host.getProject();
        InjectedLanguageManager inject = InjectedLanguageManager.getInstance(project);
        List<Pair<PsiElement, TextRange>> list = inject.getInjectedPsiFiles(host);
        if (list == null) {
            return;
        }

        Pattern skipPattern = AppSettingsState.getInstance().editLangSkip;
        Document document = host.getContainingFile().getViewProvider().getDocument();

        for (Pair<PsiElement, TextRange> pair : list) {
            PsiElement injectPsiFile = pair.first;
            String languageId = injectPsiFile.getLanguage().getID();
            if (skipPattern.matcher(languageId).matches()) {
                continue;
            }

            TextRange hostRange = host.getTextRange();
            TextRange injectRange = pair.second;

            int startThis = hostRange.getStartOffset() + injectRange.getStartOffset();
            int endThis = startThis + injectRange.getLength();
            TextRange thisRange = new TextRange(startThis, endThis);

            int start = inject.injectedToHost(injectPsiFile, 0);
            int end = inject.injectedToHost(injectPsiFile, injectPsiFile.getTextRange().getEndOffset());
            TextRange fullRange = new TextRange(start, end);

            if (!hostRange.contains(start)) {
                // only first place show, skip other
                continue;
            }
            // LineMarker is supposed to be registered for leaf elements only
            PsiElement leafAnchor = psiFile.findElementAt(startThis);
            if (leafAnchor == null) {
                leafAnchor = element;
            }
            GutterIconNavigationHandler<PsiElement> handler = editHandler(project, psiFile, startThis + 1);
            RelatedItemLineMarkerInfo<PsiElement> info = RelatedItemLineMarkerInfoCompatible.create(
                    leafAnchor, fullRange, AllIcons.General.Inline_edit,
                    p -> languageId + injectRange + hostRange + thisRange + fullRange
                            + "\n[host]\n" + (document == null ? "" : document.getText(hostRange))
                            + "\n[this]\n" + (document == null ? "" : document.getText(thisRange))
                            + "\n[full]\n" + (document == null ? "" : document.getText(fullRange))
                            + "\n[file]\n" + injectPsiFile.getText(),
                    handler, GutterIconRenderer.Alignment.RIGHT);
            if (info != null) {
                result.add(info);
            }
        }
    }

    @NotNull
    public static GutterIconNavigationHandler<PsiElement> editHandler(Project project, PsiFile psiFile, int offset) {
        return (e, elt) ->
                ApplicationManager.getApplication().invokeLater(() -> {
                    DataContext dataContext = DataManager.getInstance().getDataContext(e.getComponent());
                    // Compatible 2022.2-
                    Editor editor = dataContext.getData(LangDataKeys.EDITOR);
                    if (editor == null) {
                        // Compatible 2022.3+
                        Object object = dataContext.getData(DataKey.create("LAST_ACTIVE_FILE_EDITOR"));
                        if (object instanceof Editor) {
                            editor = (Editor) object;
                        }
                    }
                    if (editor == null) {
                        editor = FileEditorManager.getInstance(project).getSelectedTextEditor();
                    }
                    if (editor != null) {
                        try {
                            editor.getCaretModel().moveToOffset(offset);
                            quickEditAction.invoke(project, editor, psiFile);
                        } catch (IncorrectOperationException ex) {
                            LOG.warn("editHandler fail:", ex);
                        }
                    }
                });
    }
}
