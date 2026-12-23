package ua.west.jblir;

import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class RemoteTile extends TileService {

    @Override
    public void onStartListening() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean ok = IrRemote.hasEmitter(this);
        tile.setState(ok ? Tile.STATE_INACTIVE : Tile.STATE_UNAVAILABLE);
        tile.setSubtitle(getString(ok ? R.string.tile_subtitle : R.string.tile_no_ir));
        tile.updateTile();
    }

    @Override
    public void onClick() {
        // Shown over Quick Settings without collapsing the shade, like the system Bluetooth tile.
        showDialog(new PanelDialog(this));
    }
}
