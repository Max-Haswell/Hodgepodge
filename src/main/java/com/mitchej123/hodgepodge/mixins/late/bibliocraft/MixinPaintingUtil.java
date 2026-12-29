package com.mitchej123.hodgepodge.mixins.late.bibliocraft;

import java.net.URI;
import java.net.URLDecoder;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import jds.bibliocraft.PaintingUtil;

@Mixin(value = PaintingUtil.class)
public class MixinPaintingUtil {

    @Redirect(
            method = "getJarPaintings",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/net/URLDecoder;decode(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"),
            remap = false)
    private static String hodgepodge$fixJarPath(String path, String encoding) throws Exception {
        try {
            return URI.create("file://" + path).getPath();
        } catch (IllegalArgumentException e) {
            // Not a valid URI (e.g. a plain file path with spaces or backslashes): keep the original decoding.
            return URLDecoder.decode(path, encoding);
        }
    }
}
