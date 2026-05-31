package io.github.linwancen.plugin.inject.settings;

import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBTextArea;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.FormBuilder;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.border.Border;

public class AppSettingsComponent {

    private final JPanel myMainPanel;

    private final JBTextArea langBeans = new JBTextArea();
    private final JBTextArea realLangBeans = new JBTextArea();

    public AppSettingsComponent() {
        @NotNull JButton resetDefault = new JButton(I18n.message("reset.default"));
        resetDefault.addActionListener(e -> AppSettingsConfigurable.reset(AppSettingsState.DEFAULT_SETTING, this));
        Border border = new JBTextField().getBorder();
        langBeans.setBorder(border);
        realLangBeans.setBorder(border);
        realLangBeans.setEditable(false);
        myMainPanel = FormBuilder.createFormBuilder()
                .addComponent(resetDefault)
                .addLabeledComponent(new JBLabel(I18n.message("langBeanTip")), langBeans, 1, true)
                .addComponent(realLangBeans, 1)
                .addComponentFillVertically(new JPanel(), 0)
                .getPanel();
    }

    public JPanel getPanel() {
        return myMainPanel;
    }

    @NotNull
    public JComponent getPreferredFocusedComponent() {
        return langBeans;
    }

    @NotNull
    public String getLangBeans() {
        return langBeans.getText();
    }

    public void setLangBeans(@NotNull String newText) {
        langBeans.setText(newText);
    }

    @NotNull
    public String getRealLangBeans() {
        return realLangBeans.getText();
    }

    public void setRealLangBeans(@NotNull String newText) {
        realLangBeans.setText(newText);
    }
}
