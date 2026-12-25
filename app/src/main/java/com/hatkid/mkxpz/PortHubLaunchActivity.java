package com.hatkid.mkxpz;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Environment;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * PortHub's entry point: PortHub starts this with the folder of a game it prepared
 * (Internal storage/PortHub/&lt;Game&gt;) as the "porthub_game_path" extra. The game runs from
 * there and saves there, which needs file access, so this asks for that once.
 */
public class PortHubLaunchActivity extends Activity
{
    public static final String EXTRA_GAME_PATH = "porthub_game_path";

    private boolean mAsked;

    @Override
    protected void onCreate(Bundle state)
    {
        super.onCreate(state);
        mAsked = state != null && state.getBoolean("asked");
        if (!mAsked)
            decide();
    }

    @Override
    protected void onSaveInstanceState(Bundle out)
    {
        super.onSaveInstanceState(out);
        out.putBoolean("asked", mAsked);
    }

    @Override
    protected void onResume()
    {
        super.onResume();
        if (mAsked && Storage.hasAccess(this))
            openGame();
        else if (mAsked)
            finish();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results)
    {
        // Android 10 and older; onResume() follows and goes on from there
    }

    private void decide()
    {
        String path = getIntent().getStringExtra(EXTRA_GAME_PATH);
        if (path == null || !new File(path).isDirectory() && Storage.hasAccess(this)) {
            finish();
            return;
        }
        // Some devices let the player in without the permission
        if (Storage.hasAccess(this) || usable(new File(path))) {
            openGame();
            return;
        }
        String shown = path.replace(Environment.getExternalStorageDirectory().getPath(), "Internal storage");
        new AlertDialog.Builder(this)
            .setTitle("Allow the player to open the game")
            .setMessage("PortHub copied the game to " + shown + ". To run it from there, allow access to files on the next screen, then come back.")
            .setCancelable(false)
            .setPositiveButton("Continue", (d, w) -> {
                Storage.request(this);
                mAsked = true;
            })
            .setNegativeButton("Cancel", (d, w) -> finish())
            .show();
    }

    /**
     * Whether the game can run from this folder without the permission. Being able to list it says little: Android may
     * show the folder and hide or refuse the files. So read each file beside the game's, and write one.
     */
    private static boolean usable(File dir)
    {
        File[] entries = dir.listFiles();
        if (entries == null)
            return false;
        boolean any = false;
        for (File f : entries) {
            if (!f.isFile())
                continue;
            try (FileInputStream in = new FileInputStream(f)) {
                in.read();
                any = true;
            } catch (IOException e) {
                return false;
            }
        }
        File trial = new File(dir, ".porthub-write-test");
        try (FileOutputStream out = new FileOutputStream(trial)) {
            out.write(1);
        } catch (IOException e) {
            return false;
        }
        return trial.delete() && any;
    }

    private void openGame()
    {
        mAsked = false;
        File dir = new File(getIntent().getStringExtra(EXTRA_GAME_PATH));
        Intent i = new Intent(this, MainActivity.class);
        i.putExtra(MainActivity.EXTRA_GAME_PATH, dir.getAbsolutePath());
        i.putExtra(MainActivity.EXTRA_GAME_ID, "porthub_" + dir.getName().replaceAll("[^A-Za-z0-9._-]", "_"));
        startActivity(i);
        finish();
    }
}
