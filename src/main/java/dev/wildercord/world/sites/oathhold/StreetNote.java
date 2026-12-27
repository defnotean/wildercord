package dev.wildercord.world.sites.oathhold;

import net.minecraft.core.BlockPos;

/** All addresses are local to this copy of the city, including the flying
 * garden. Reading a page never asks a chunk to load. */
record StreetNote(int x,int y,int z,String line){
    StreetNote(BlockPos at,String line){this(at.getX(),at.getY(),at.getZ(),line);}
    BlockPos at(BlockPos home){return home.offset(x,y,z);}
}
