package net.ashpapi.gluon.access;

import java.util.Set;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

public interface GluonActiveNavigationHost {
    void gluon$addActiveNavigation(PathNavigation navigation);
    void gluon$removeActiveNavigation(PathNavigation navigation);
    Set<PathNavigation> gluon$getActiveNavigations();
}
