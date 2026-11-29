package com.example;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DimensionHasher {
    public static long generateSeed(String bookText) {
        List<String> modIds = new ArrayList<>();
        for (ModContainer mod : Loader.instance().getActiveModList()) {
            modIds.add(mod.getModId());
        }
        Collections.sort(modIds);
        String modString = String.join(",", modIds);
        String combinedText = bookText + "|" + modString;

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(combinedText.getBytes(StandardCharsets.UTF_8));
            long seed = 0;
            for (int i = 0; i < 8; i++) {
                seed = (seed << 8) | (hashBytes[i] & 0xFF);
            }
            return seed;
        } catch (Exception e) {
            return combinedText.hashCode();
        }
    }
}