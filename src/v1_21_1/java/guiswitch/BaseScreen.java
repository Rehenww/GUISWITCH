package guiswitch;

import net.minecraft.*;

/** Masukan sentuh dan keyboard dalam satu bentuk untuk semua versi (1.21.1). */
public abstract class BaseScreen extends class_437 {
    protected BaseScreen(class_2561 title) {
        super(title);
    }

    protected boolean click(double x, double y, int button) { return super.method_25402(x, y, button); }

    protected boolean drag(double x, double y, int button, double dx, double dy) {
        return super.method_25403(x, y, button, dx, dy);
    }

    protected boolean release(double x, double y, int button) { return super.method_25406(x, y, button); }

    protected boolean type(char c, int modifiers) { return super.method_25400(c, modifiers); }

    protected boolean key(int key, int scan, int modifiers) { return super.method_25404(key, scan, modifiers); }

    @Override
    public boolean method_25402(double x, double y, int button) { return click(x, y, button); }

    @Override
    public boolean method_25403(double x, double y, int button, double dx, double dy) {
        return drag(x, y, button, dx, dy);
    }

    @Override
    public boolean method_25406(double x, double y, int button) { return release(x, y, button); }

    @Override
    public boolean method_25400(char c, int modifiers) { return type(c, modifiers); }

    @Override
    public boolean method_25404(int key, int scan, int modifiers) { return key(key, scan, modifiers); }
}
