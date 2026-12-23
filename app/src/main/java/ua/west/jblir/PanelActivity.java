package ua.west.jblir;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;

/** Long-press on the tile opens the same panel as an activity. */
public final class PanelActivity extends Activity {

    private PanelController controller;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.panel);
        Window w = getWindow();
        w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        w.setGravity(Gravity.CENTER);
        setFinishOnTouchOutside(true);
        controller = new PanelController(this, findViewById(R.id.content), w);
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
