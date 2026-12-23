package ua.west.jblir;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import java.util.function.Consumer;

/** Wires the panel layout to the IR remote. Shared by the Quick Settings dialog and the fallback activity. */
final class PanelController {

    private static final long REPEAT_DELAY_MS = 420;
    private static final long REPEAT_EVERY_MS = 170;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Window window;
    private final IrRemote ir;
    private final SharedPreferences prefs;
    private final View root;
    private final Consumer<Boolean> blurListener = this::applyBlur;

    private final int[] sourceIds = {R.id.src_hdmi, R.id.src_optical, R.id.src_bt, R.id.src_aux, R.id.src_usb};
    private final IrRemote.Cmd[] sourceCmds = {IrRemote.Cmd.HDMI_ARC, IrRemote.Cmd.OPTICAL,
            IrRemote.Cmd.BLUETOOTH, IrRemote.Cmd.AUX, IrRemote.Cmd.USB};

    PanelController(Context context, View root, Window window) {
        this.root = root;
        this.window = window;
        ir = new IrRemote(context);
        prefs = context.getSharedPreferences("state", Context.MODE_PRIVATE);

        bind(R.id.power, IrRemote.Cmd.POWER, false);
        bind(R.id.vol_down, IrRemote.Cmd.VOLUME_DOWN, true);
        bind(R.id.vol_up, IrRemote.Cmd.VOLUME_UP, true);
        bind(R.id.mute, IrRemote.Cmd.MUTE, false);
        bind(R.id.bass_down, IrRemote.Cmd.BASS_DOWN, true);
        bind(R.id.bass_up, IrRemote.Cmd.BASS_UP, true);
        bind(R.id.surround, IrRemote.Cmd.SURROUND, false);
        bind(R.id.sound_mode, IrRemote.Cmd.SOUND_MODE, false);
        bind(R.id.night, IrRemote.Cmd.NIGHT_MODE, false);
        bind(R.id.beeps, IrRemote.Cmd.AUDIO_FEEDBACK, false);

        String saved = prefs.getString("source", null);
        for (int i = 0; i < sourceIds.length; i++) {
            final int idx = i;
            View v = root.findViewById(sourceIds[i]);
            v.setSelected(sourceCmds[i].name().equals(saved));
            v.setOnTouchListener(new Press(null, false));
            v.setOnClickListener(x -> selectSource(idx));
        }

        if (!ir.available()) {
            disableAll(root);
            root.findViewById(R.id.status).setVisibility(View.VISIBLE);
        }
    }

    /** Call when the window is attached: glass when the system allows blur, solid otherwise (e.g. battery saver). */
    void attach() {
        window.getWindowManager().addCrossWindowBlurEnabledListener(root.getContext().getMainExecutor(), blurListener);
    }

    void detach() {
        window.getWindowManager().removeCrossWindowBlurEnabledListener(blurListener);
        handler.removeCallbacksAndMessages(null);
    }

    private void applyBlur(boolean enabled) {
        window.setBackgroundDrawableResource(enabled ? R.drawable.panel_bg : R.drawable.panel_bg_solid);
        WindowManager.LayoutParams lp = window.getAttributes();
        if (enabled) lp.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
        else lp.flags &= ~WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
        window.setAttributes(lp);
    }

    private void selectSource(int idx) {
        ir.send(sourceCmds[idx]);
        for (int i = 0; i < sourceIds.length; i++) {
            root.findViewById(sourceIds[i]).setSelected(i == idx);
        }
        prefs.edit().putString("source", sourceCmds[idx].name()).apply();
    }

    private void bind(int id, IrRemote.Cmd cmd, boolean repeat) {
        View v = root.findViewById(id);
        v.setOnTouchListener(new Press(repeat ? () -> ir.send(cmd) : null, repeat));
        v.setOnClickListener(x -> ir.send(cmd));
    }

    private void disableAll(View v) {
        if (v.getId() == R.id.status) return;
        if (v.isClickable()) {
            v.setEnabled(false);
            v.setAlpha(0.35f);
        }
        if (v instanceof ViewGroup g) {
            for (int i = 0; i < g.getChildCount(); i++) disableAll(g.getChildAt(i));
        }
    }

    /** ColorOS-like press: shrink + haptic; optional auto-repeat while held. */
    private final class Press implements View.OnTouchListener {
        private final Runnable action;
        private final boolean repeat;
        private boolean cancelled;
        private View view;

        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                action.run();
                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                handler.postDelayed(this, REPEAT_EVERY_MS);
            }
        };

        Press(Runnable action, boolean repeat) {
            this.action = action;
            this.repeat = repeat;
        }

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            if (!v.isEnabled()) return false;
            view = v;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> {
                    cancelled = false;
                    v.drawableHotspotChanged(e.getX(), e.getY());
                    v.setPressed(true);
                    v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(90).start();
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    if (repeat) {
                        action.run();
                        handler.postDelayed(tick, REPEAT_DELAY_MS);
                    }
                }
                case MotionEvent.ACTION_MOVE -> {
                    boolean inside = e.getX() >= 0 && e.getY() >= 0
                            && e.getX() <= v.getWidth() && e.getY() <= v.getHeight();
                    if (!inside && !cancelled) {
                        cancelled = true;
                        release(v);
                    }
                }
                case MotionEvent.ACTION_UP -> {
                    release(v);
                    if (!repeat && !cancelled) v.performClick();
                }
                case MotionEvent.ACTION_CANCEL -> release(v);
                default -> { }
            }
            return true;
        }

        private void release(View v) {
            handler.removeCallbacks(tick);
            v.setPressed(false);
            v.animate().scaleX(1f).scaleY(1f).setDuration(160).start();
        }
    }
}
