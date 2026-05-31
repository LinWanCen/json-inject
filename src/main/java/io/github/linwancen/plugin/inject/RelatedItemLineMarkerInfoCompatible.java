package io.github.linwancen.plugin.inject;

import com.intellij.codeHighlighting.Pass;
import com.intellij.codeInsight.daemon.GutterIconNavigationHandler;
import com.intellij.codeInsight.daemon.RelatedItemLineMarkerInfo;
import com.intellij.openapi.editor.markup.GutterIconRenderer;
import com.intellij.openapi.util.NotNullFactory;
import com.intellij.openapi.util.NotNullLazyValue;
import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiElement;
import com.intellij.util.Function;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.util.Collections;
import java.util.List;

public class RelatedItemLineMarkerInfoCompatible {
    private static final Logger LOG = LoggerFactory.getLogger(RelatedItemLineMarkerInfoCompatible.class);

    @Nullable
    @SuppressWarnings({"unchecked"})
    public static <T extends PsiElement> RelatedItemLineMarkerInfo<T> create(
            T element,
            TextRange range,
            Icon icon,
            Function<? super T, String> tooltipProvider,
            GutterIconNavigationHandler<T> navHandler,
            GutterIconRenderer.Alignment alignment
    ) {
        Class<?> clazz = RelatedItemLineMarkerInfo.class;
        try {
            //noinspection JavaReflectionMemberAccess
            Constructor<?> ctor = clazz.getConstructor(
                    PsiElement.class, TextRange.class, Icon.class,
                    Function.class, GutterIconNavigationHandler.class,
                    GutterIconRenderer.Alignment.class,
                    NotNullFactory.class
            );
            return (RelatedItemLineMarkerInfo<T>) ctor.newInstance(
                    element, range, icon, tooltipProvider, navHandler, alignment,
                    (NotNullFactory<Object>) () -> Collections.EMPTY_LIST);
        } catch (Throwable ignore) {
        }

        try {
            Constructor<?> ctor = clazz.getConstructor(
                    PsiElement.class, TextRange.class, Icon.class, int.class,
                    Function.class, GutterIconNavigationHandler.class,
                    GutterIconRenderer.Alignment.class,
                    NotNullLazyValue.class
            );
            NotNullLazyValue<List<Object>> targets = NotNullLazyValue.createConstantValue(Collections.EMPTY_LIST);
            int updatePass = Pass.LINE_MARKERS;
            return (RelatedItemLineMarkerInfo<T>) ctor.newInstance(
                    element, range, icon, updatePass, tooltipProvider, navHandler, alignment, targets
            );
        } catch (Exception ignore) {
        }

        StringBuilder builder = new StringBuilder("RelatedItemLineMarkerInfoCompatible newInstance fail.\n");
        URL c = clazz.getResource(clazz.getSimpleName() + ".class");
        if (c != null) {
            builder.append(c.getPath()).append("\n\n");
        }
        for (Constructor<?> constructor : clazz.getConstructors()) {
            builder.append(constructor.getName()).append("(\n");
            for (Class<?> parameterType : constructor.getParameterTypes()) {
                builder.append(parameterType.getName()).append(",\n");
            }
            builder.append(")\n\n");
        }
        LOG.error(builder.toString());

        return null;
    }
}