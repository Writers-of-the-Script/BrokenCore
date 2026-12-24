package net.thebrokenscript.brokencore.impl.mixin.devtool;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.thebrokenscript.brokencore.impl.debug.info.DebugBrainDump;
import net.thebrokenscript.brokencore.impl.debug.info.DebugGoalInfo;
import net.thebrokenscript.brokencore.impl.debug.info.DebugPathInfo;
import net.thebrokenscript.brokencore.impl.debug.subscriptions.DebugSubscriptions;
import net.thebrokenscript.brokencore.impl.debug.util.DebugValueSource;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.BrainDebugExt;
import net.thebrokenscript.brokencore.impl.mixinterfaces.debug.MobDebugExt;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Mixin(Mob.class)
public abstract class MobMixin extends LivingEntity implements DebugValueSource, MobDebugExt {
    protected MobMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Shadow
    public abstract PathNavigation getNavigation();

    @Shadow @Final protected GoalSelector goalSelector;

    @Override
    public void bc$registerDebugValues(final @NotNull ServerLevel level, final @NotNull Registration registration) {
        bc$registerMobDebugValues(level, registration);
    }

    @Override
    public void bc$registerMobDebugValues(final @NotNull ServerLevel level, final Registration registration) {
        registration.register(
            DebugSubscriptions.ENTITY_PATHS, () -> {
                Path path = this.getNavigation().getPath();
                return path != null && path.debugData() != null ?
                       new DebugPathInfo(path.copy(), this.getNavigation().getMaxDistanceToWaypoint()) :
                       null;
            }
        );

        registration.register(
            DebugSubscriptions.GOAL_SELECTORS, () -> {
                Set<WrappedGoal> availableGoals = this.goalSelector.getAvailableGoals();
                List<DebugGoalInfo.DebugGoal> goalInfo = new ArrayList<>(availableGoals.size());
                availableGoals.forEach(goal -> goalInfo.add(new DebugGoalInfo.DebugGoal(
                    goal.getPriority(),
                    goal.isRunning(),
                    goal.getGoal().getClass().getSimpleName()
                )));
                return new DebugGoalInfo(goalInfo);
            }
        );

        if (!((BrainDebugExt) this.brain).bc$isBrainDead()) {
            registration.register(DebugSubscriptions.BRAINS, () -> DebugBrainDump.takeBrainDump(level, this));
        }
    }
}
