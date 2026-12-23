package ua.west.jblir;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;

/** The panel as a dialog over Quick Settings, like the system Bluetooth tile: the shade stays open behind it. */
final class PanelDialog extends Dialog {

    private PanelController controller;

    PanelDialog(Context context) {
        super(context, R.style.Panel);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.panel);
        setCanceledOnTouchOutside(true);
        Window w = getWindow();
        w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        w.setGravity(Gravity.CENTER);
        controller = new PanelController(getContext(), findViewById(R.id.content), w);
    }

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        controller.attach();
    }

    @Override
    public void onDetachedFromWindow() {
        controller.detach();
        super.onDetachedFromWindow();
    }
}
