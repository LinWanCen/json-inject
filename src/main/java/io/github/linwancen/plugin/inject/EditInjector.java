package io.github.linwancen.plugin.inject;

import com.intellij.codeInsight.daemon.GutterIconNavigationHandler;
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo;
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerProvider;
import com.intellij.codeInsight.intention.impl.QuickEditAction;
import com.intellij.icons.AllIcons;
import com.intellij.ide.DataManager;
import com.intellij.lang.injection.InjectedLanguageManager;
import com.intellij.openapi.actionSystem.DataContext;
import com.intellij.openapi.actionSystem.LangDataKeys;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.editor.markup.GutterIconRenderer;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Pair;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiLanguageInjectionHost;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.util.IncorrectOperationException;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.List;

public class EditInjector extends RelatedItemLineMarkerProvider {

    private static final QuickEditAction quickEditAction = new QuickEditAction();

    @Override
    protected void collectNavigationMarkers(@NotNull PsiElement element, @NotNull Collection<?
            super RelatedItemLineMarkerInfo> result) {
        if (!(element instanceof PsiLanguageInjectionHost)) {
            return;
        }
        PsiFile psiFile = element.getContainingFile();
        PsiLanguageInjectionHost host = (PsiLanguageInjectionHost) element;
        PsiElement parent = host.getParent();
        PsiLanguageInjectionHost[] hosts;
        if (parent != null && RegexpInjector.isMultiStr(parent)) {
            hosts = PsiTreeUtil.getChildrenOfType(parent, PsiLanguageInjectionHost.class);
        } else {
            hosts = new PsiLanguageInjectionHost[]{host};
        }
        if (hosts == null || hosts.length == 0) {
            return;
        }
        if (hosts[0] != host) {
            return;
        }
        Project project = host.getProject();
        InjectedLanguageManager inject = InjectedLanguageManager.getInstance(project);
        List<Pair<PsiElement, TextRange>> list = inject.getInjectedPsiFiles(host);
        if (list == null) {
            return;
        }
        for (Pair<PsiElement, TextRange> pair : list) {
            if (pair.first.getLanguage().getID().equals("RegExp")) {
                continue;
            }
            int offset = host.getTextRange().getStartOffset() + pair.getSecond().getStartOffset();
            GutterIconNavigationHandler<PsiElement> handler = editHandler(project, psiFile, offset);
            RelatedItemLineMarkerInfo<PsiElement> info = RelatedItemLineMarkerInfoCompatible.create(
                    element, element.getTextRange(), AllIcons.General.Inline_edit,
                    p -> "Edit", handler, GutterIconRenderer.Alignment.RIGHT);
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
                    Editor editor = dataContext.getData(LangDataKeys.EDITOR);
                    if (editor != null) {
                        try {
                            editor.getCaretModel().moveToOffset(offset);
                            quickEditAction.invoke(project, editor, psiFile);
                        } catch (IncorrectOperationException ignored) {
                        }
                    }
                });
    }
}
