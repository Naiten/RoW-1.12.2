package net.railsofwar.row.stock.core.plugin;

import net.railsofwar.row.common.math.rota.RotaVec;

public interface IDriveableTruck{
    RotaVec getDriverPos();
    RotaVec getDriverPosRear();
    RotaVec getDriverPosFront();
    int getNextPass();
    void setNextPass(int p);
}
