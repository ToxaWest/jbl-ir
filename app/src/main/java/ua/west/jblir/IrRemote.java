package ua.west.jblir;

import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.util.Log;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * JBL Bar Studio IR codes (NEC extended, 38 kHz).
 * Codes from github.com/potchin/hass-jbl-bar-studio (LIRC scancodes, address 16 bit + command 8 bit).
 * The LIRC address's high byte is the first byte on the wire; every byte goes LSB first.
 */
final class IrRemote {

    enum Cmd {
        POWER(0x8474, 0xFF),
        VOLUME_UP(0x8070, 0xC7),
        VOLUME_DOWN(0x8070, 0xC8),
        MUTE(0x8070, 0xC1),
        BASS_UP(0x8070, 0xEC),
        BASS_DOWN(0x8070, 0xED),
        SURROUND(0x8070, 0xAE),
        AUDIO_FEEDBACK(0x8070, 0xEA),
        HDMI_ARC(0x8070, 0xB9),
        OPTICAL(0x8070, 0xF9),
        BLUETOOTH(0x8070, 0xBA),
        AUX(0x8070, 0xB4),
        USB(0x8676, 0xB5),
        SOUND_MODE(0x8676, 0xAF),
        NIGHT_MODE(0x8272, 0x96);

        final int[] pattern;

        Cmd(int address, int command) {
            pattern = nec((address >> 8) & 0xFF, address & 0xFF, command);
        }
    }

    private static final String TAG = "JblIr";
    private static final int CARRIER_HZ = 38_000;
    private static final int MARK = 562, ZERO = 562, ONE = 1687;

    private static final ExecutorService SENDER = Executors.newSingleThreadExecutor();

    private final ConsumerIrManager ir;

    IrRemote(Context context) {
        ir = context.getSystemService(ConsumerIrManager.class);
    }

    static boolean hasEmitter(Context context) {
        ConsumerIrManager m = context.getSystemService(ConsumerIrManager.class);
        return m != null && m.hasIrEmitter();
    }

    boolean available() {
        return ir != null && ir.hasIrEmitter();
    }

    void send(Cmd cmd) {
        if (!available()) return;
        SENDER.execute(() -> {
            try {
                ir.transmit(CARRIER_HZ, cmd.pattern);
            } catch (RuntimeException e) {
                Log.w(TAG, "IR transmit failed: " + cmd, e);
            }
        });
    }

    /** One NEC frame in microseconds: leader, 32 data bits, stop mark. */
    static int[] nec(int addr0, int addr1, int command) {
        int[] bytes = {addr0, addr1, command & 0xFF, ~command & 0xFF};
        int[] out = new int[2 + 64 + 1];
        int i = 0;
        out[i++] = 9000;
        out[i++] = 4500;
        for (int b : bytes) {
            for (int bit = 0; bit < 8; bit++) {
                out[i++] = MARK;
                out[i++] = ((b >> bit) & 1) != 0 ? ONE : ZERO;
            }
        }
        out[i] = MARK;
        return out;
    }
}
