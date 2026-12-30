package com.mitchej123.hodgepodge.mixins.hooks;

import java.util.ArrayList;

import net.minecraft.nbt.NBTTagList;

import thaumcraft.common.entities.golems.Marker;

public class ThaumcraftMixinMethods {

    public static ArrayList<Marker> overwriteMarkersDimID(NBTTagList nbtTagList, ArrayList<Marker> markers) {
        if (markers == null) return null;
        // a damaged or hand-edited save can have more marker entries than the rebuilt list has markers
        final int count = Math.min(nbtTagList.tagCount(), markers.size());
        for (int i = 0; i < count; i++) {
            markers.get(i).dim = nbtTagList.getCompoundTagAt(i).getInteger("dim");
        }
        return markers;
    }

}
