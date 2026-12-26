package guiswitch;

import net.minecraft.*;

/** Masukan sentuh dan keyboard dalam satu bentuk untuk semua versi (1.21.11). */
public abstract class BaseScreen extends class_437 {
    private class_11909 clickEvent, releaseEvent;
    private boolean doubled;
    private class_11908 keyEvent;
    private class_11905 charEvent;

    protected BaseScreen(class_2561 title) {
        super(title);
    }

    /** Menu GuiSwitch tidak memakai latar buram bawaan. */
    @Override
    public void method_25420(class_332 ctx, int mouseX, int mouseY, float delta) {}

    protected boolean click(double x, double y, int button) {
        return clickEvent != null && super.method_25402(clickEvent, doubled);
    }

    protected boolean drag(double x, double y, int button, double dx, double dy) {
        return false;
    }

    protected boolean release(double x, double y, int button) {
        return releaseEvent != null && super.method_25406(releaseEvent);
    }

    protected boolean type(char c, int modifiers) {
        return charEvent != null && super.method_25400(charEvent);
    }

    protected boolean key(int key, int scan, int modifiers) {
        return keyEvent != null && super.method_25404(keyEvent);
    }

    @Override
    public boolean method_25402(class_11909 event, boolean isDouble) {
        clickEvent = event;
        doubled = isDouble;
        return click(event.comp_4798(), event.comp_4799(), event.method_74245());
    }

    @Override
    public boolean method_25403(class_11909 event, double dx, double dy) {
        return drag(event.comp_4798(), event.comp_4799(), event.method_74245(), dx, dy);
    }

    @Override
    public boolean method_25406(class_11909 event) {
        releaseEvent = event;
        return release(event.comp_4798(), event.comp_4799(), event.method_74245());
    }

    @Override
    public boolean method_25400(class_11905 event) {
        charEvent = event;
        boolean handled = false;
        for (char c : event.method_74226().toCharArray()) handled |= type(c, event.comp_4794());
        return handled;
    }

    @Override
    public boolean method_25404(class_11908 event) {
        keyEvent = event;
        return key(event.comp_4795(), event.comp_4796(), event.comp_4797());
    }
}
