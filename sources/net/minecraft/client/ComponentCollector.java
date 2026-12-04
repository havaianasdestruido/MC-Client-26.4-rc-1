package net.minecraft.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.FormattedText;

/* loaded from: client (1).jar:net/minecraft/client/ComponentCollector.class */
public class ComponentCollector {
    private List<FormattedText> parts = new ArrayList();

    public void append(final FormattedText component) {
        this.parts.add(component);
    }

    public FormattedText getResult() {
        int size = this.parts.size();
        if (size == 0) {
            return null;
        }
        if (size == 1) {
            return (FormattedText) this.parts.getFirst();
        }
        return FormattedText.composite(this.parts);
    }

    public FormattedText getResultOrEmpty() {
        FormattedText result = getResult();
        return result != null ? result : FormattedText.EMPTY;
    }

    public void reset() {
        int size = this.parts.size();
        if (size > 0) {
            if (size == 1) {
                this.parts.clear();
            } else {
                this.parts = new ArrayList();
            }
        }
    }
}
