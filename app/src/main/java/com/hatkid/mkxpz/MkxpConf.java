package com.hatkid.mkxpz;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;

/** Games made for the original mkxp: their mkxp.conf, and a program that isn't named Game.exe. */
final class MkxpConf
{
    private MkxpConf() {}

    /**
     * The name its files share (Engine.ini and Engine.rgssad: "Engine"), or null when it is
     * the usual "Game". mkxp.conf names it; without one, an .ini next to an archive does.
     */
    static String execName(File dir)
    {
        if (new File(dir, "Game.ini").isFile())
            return null;
        for (String[] kv : read(dir))
            if (kv[0].equals("execName") && new File(dir, kv[1] + ".ini").isFile())
                return kv[1];
        File[] files = dir.listFiles();
        if (files == null)
            return null;
        String found = null;
        long size = 0;
        for (File f : files) {
            int dot = f.getName().lastIndexOf('.');
            if (dot <= 0 || !f.getName().substring(dot).matches("\\.(rgssad|rgss2a|rgss3a)"))
                continue;
            String name = f.getName().substring(0, dot);
            // A small launcher may have its own archive: the game is the big one
            if (f.length() > size && new File(dir, name + ".ini").isFile()) {
                found = name;
                size = f.length();
            }
        }
        return found;
    }

    /** Adds the game's own mkxp.conf settings that still mean something here. */
    static void apply(File dir, JSONObject conf, JSONArray preload) throws JSONException
    {
        for (String[] kv : read(dir)) {
            switch (kv[0]) {
                case "preloadScript": preload.put(kv[1].replace('\\', '/')); break;
                case "rgssVersion": conf.put(kv[0], Integer.parseInt(kv[1])); break;
                case "smoothScaling":
                case "solidFonts": conf.put(kv[0], Boolean.parseBoolean(kv[1])); break;
                default: break;
            }
        }
    }

    static boolean exists(File dir)
    {
        return new File(dir, "mkxp.conf").isFile() && !new File(dir, "mkxp.json").isFile();
    }

    private static java.util.List<String[]> read(File dir)
    {
        java.util.List<String[]> out = new java.util.ArrayList<>();
        if (!exists(dir))
            return out;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(new File(dir, "mkxp.conf")), "UTF-8"))) {
            String l;
            while ((l = r.readLine()) != null) {
                int eq = l.indexOf('=');
                if (eq > 0 && !l.trim().startsWith("#"))
                    out.add(new String[] {l.substring(0, eq).trim(), l.substring(eq + 1).trim()});
            }
        } catch (Exception e) {
            android.util.Log.w("mkxp-z", "Cannot read mkxp.conf", e);
        }
        return out;
    }
}
