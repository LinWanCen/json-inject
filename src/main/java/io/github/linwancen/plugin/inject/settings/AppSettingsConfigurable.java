package io.github.linwancen.plugin.inject.settings;

import com.intellij.openapi.options.Configurable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class AppSettingsConfigurable implements Configurable {

    @SuppressWarnings("NotNullFieldNotInitialized")
    @NotNull
    private AppSettingsComponent mySettingsComponent;

    @NotNull
    @Override
    public String getDisplayName() {
        return "JSON Inject";
    }

    @NotNull
    @Override
    public JComponent getPreferredFocusedComponent() {
        return mySettingsComponent.getPreferredFocusedComponent();
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        @NotNull Project[] projects = ProjectManager.getInstance().getOpenProjects();
        mySettingsComponent = new AppSettingsComponent(projects.length > 0 ? projects[0] : null);
        return mySettingsComponent.getPanel();
    }

    @Override
    public boolean isModified() {
        @NotNull AppSettingsState settings = AppSettingsState.getInstance();
        return !mySettingsComponent.getLangBeans().equals(settings.getLangBeans())
                || !mySettingsComponent.getEditLangSkip().equals(settings.getEditLangSkip());
    }

    @Override
    public void apply() {
        @NotNull AppSettingsState settings = AppSettingsState.getInstance();
        settings.setEditLangSkip(mySettingsComponent.getEditLangSkip());
        settings.setLangBeans(mySettingsComponent.getLangBeans());
        String langBeans = settings.getLangBeans();
        if (langBeans.equals(mySettingsComponent.getLangBeans())) {
            mySettingsComponent.setRealLangBeans("");
        } else {
            mySettingsComponent.setRealLangBeans(langBeans);
        }
    }

    @Override
    public void reset() {
        @NotNull AppSettingsState settings = AppSettingsState.getInstance();
        reset(settings, mySettingsComponent);
    }

    static void reset(@NotNull AppSettingsState settings, @NotNull AppSettingsComponent mySettingsComponent) {
        mySettingsComponent.setEditLangSkip(settings.getEditLangSkip());
        mySettingsComponent.setLangBeans(settings.getLangBeans());
    }

    @Override
    public void disposeUIResources() {
        //noinspection ConstantConditions
        mySettingsComponent = null;
    }

}
