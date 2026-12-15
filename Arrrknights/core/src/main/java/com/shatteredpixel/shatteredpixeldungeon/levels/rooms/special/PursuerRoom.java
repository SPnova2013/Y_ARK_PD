package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.miniboss.EmperorPursuer;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfLiquidFlame;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.Point;

public class PursuerRoom extends SpecialRoom {
    @Override
    public int maxHeight() { return 12; }
    public int maxWidth() { return 12; }
    public int minHeight() { return 9; }
    public int minWidth() { return 9; }

    public void paint(Level level ) {

        Painter.fill( level, this, Terrain.WALL );
        Painter.fill( level, this, 1, Terrain.EMPTY_SP );

        Door entrance = entrance();

        entrance.set( Door.Type.BARRICADE );

        Point c = center();
        int cx = c.x;
        int cy = c.y;
        EmperorPursuer Pursuer = new EmperorPursuer();
        Pursuer.pos = cx + cy * level.width();
        level.mobs.add( Pursuer );

        level.addItemToSpawn( new PotionOfLiquidFlame() );
    }
}
