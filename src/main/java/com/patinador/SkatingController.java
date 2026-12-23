package com.patinador;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;

/** Um por aldeão patinador: busca, deslocamento, patinação e truques. */
public final class SkatingController {
    private enum Phase { IDLE, GOING, SKATING }

    private final Villager villager;
    private Phase phase = Phase.IDLE;
    private int timer;
    private BlockPos target;
    private float heading;
    private double speed;
    private double cruise;
    private int trickTimer;
    private int trickLeft;

    public SkatingController(Villager villager) {
        this.villager = villager;
        this.timer = 40 + villager.getRandom().nextInt(100);
    }

    public void tick(ServerLevel level) {
        if (busy()) {
            if (phase != Phase.IDLE) {
                stop(200);
            }
            return;
        }
        switch (phase) {
            case IDLE -> idle(level);
            case GOING -> going(level);
            case SKATING -> skate(level);
        }
    }

    private boolean busy() {
        Brain<Villager> brain = villager.getBrain();
        return villager.isSleeping()
                || villager.isTrading() || villager.isPassenger()
                || villager.isLeashed() || villager.isInWater() || villager.hurtTime > 0
                || brain.isActive(Activity.PANIC) || brain.isActive(Activity.REST)
                || brain.isActive(Activity.RAID) || brain.isActive(Activity.PRE_RAID)
                || brain.isActive(Activity.HIDE)
                || brain.hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE);
    }

    private void idle(ServerLevel level) {
        if (--timer > 0) {
            return;
        }
        timer = 100 + villager.getRandom().nextInt(80);
        target = IceFinder.find(level, villager);
        if (target != null) {
            phase = Phase.GOING;
            timer = 300; // desiste depois de 15 s
        }
    }

    private void going(ServerLevel level) {
        if (IceFinder.isSkateable(level, villager.blockPosition().below())) {
            start();
        } else if (--timer <= 0 || !IceFinder.isSkateable(level, target.below())) {
            stop(400);
        } else if (timer % 20 == 0) {
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, 0.55F, 0));
        }
    }

    private void start() {
        RandomSource random = villager.getRandom();
        phase = Phase.SKATING;
        timer = 400 + random.nextInt(600);
        heading = villager.getYRot();
        speed = 0.05;
        target = null;
        trickTimer = nextTrickDelay();
        trickLeft = 0;
        animate(Trick.NONE);
    }

    private void skate(ServerLevel level) {
        RandomSource random = villager.getRandom();
        BlockPos feet = villager.blockPosition();
        // Saiu do gelo (empurrão, gelo quebrado): volta ao normal.
        if (villager.onGround() && !level.getBlockState(feet.below()).is(net.minecraft.world.level.block.Blocks.ICE)) {
            stop(200);
            return;
        }
        if (--timer <= 0 && trickLeft == 0) {
            stop(300 + random.nextInt(600));
            return;
        }
        villager.getNavigation().stop();
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        if (target == null || target.distToCenterSqr(villager.position()) < 2.0 || random.nextInt(100) == 0) {
            target = waypoint(level, feet);
            cruise = Config.maxSpeed * (0.55 + random.nextDouble() * 0.45);
        }
        double wanted = cruise;
        if (target != null) {
            float desired = (float) (Mth.atan2(target.getZ() + 0.5 - villager.getZ(),
                    target.getX() + 0.5 - villager.getX()) * Mth.RAD_TO_DEG) - 90.0F;
            heading = Mth.approachDegrees(heading, desired, 5.0F);
        } else {
            wanted = 0.04;
        }

        // Olha à frente para não sair do gelo nem bater em paredes.
        if (!clearAhead(level, heading, 0.5 + speed * 5)) {
            wanted = 0.04;
            heading += clearAhead(level, heading + 60, 1.0) ? 12.0F : -12.0F;
            speed *= 0.85;
            target = null;
        }
        speed += Mth.clamp(wanted - speed, -0.012, 0.006);

        Vec3 dir = Vec3.directionFromRotation(0, heading);
        boolean safe = clearAhead(level, heading, 0.4);
        double move = safe ? speed : 0;
        villager.setDeltaMovement(dir.x * move, villager.getDeltaMovement().y, dir.z * move);
        villager.setYRot(heading);
        villager.setYBodyRot(heading);
        villager.setYHeadRot(heading);

        tricks(random);
    }

    private void tricks(RandomSource random) {
        if (trickLeft > 0) {
            if (--trickLeft == 0) {
                animate(Trick.NONE);
                trickTimer = nextTrickDelay();
            }
            return;
        }
        if (--trickTimer > 0 || !villager.onGround()) {
            return;
        }
        Trick trick = Trick.byId(1 + random.nextInt(Trick.values().length - 1));
        trickLeft = trick.duration;
        animate(trick);
        if (trick == Trick.JUMP || trick == Trick.SPIN_JUMP) {
            Vec3 m = villager.getDeltaMovement();
            villager.setDeltaMovement(m.x, trick == Trick.SPIN_JUMP ? 0.45 : 0.36, m.z);
        } else if (trick == Trick.SWERVE) {
            heading += random.nextBoolean() ? 45 : -45;
            target = waypoint((ServerLevel) villager.level(), villager.blockPosition());
        }
    }

    private int nextTrickDelay() {
        return Config.minTrickTicks
                + villager.getRandom().nextInt(Config.maxTrickTicks - Config.minTrickTicks + 1);
    }

    private BlockPos waypoint(ServerLevel level, BlockPos feet) {
        RandomSource random = villager.getRandom();
        for (int i = 0; i < 12; i++) {
            BlockPos p = feet.offset(random.nextInt(13) - 6, 0, random.nextInt(13) - 6);
            if (p.distSqr(feet) >= 9 && IceFinder.isSkateable(level, p.below())) {
                return p;
            }
        }
        return null;
    }

    private boolean clearAhead(ServerLevel level, float yaw, double distance) {
        Vec3 ahead = villager.position().add(Vec3.directionFromRotation(0, yaw).scale(distance));
        BlockPos floor = BlockPos.containing(ahead.x, villager.getY() - 0.2, ahead.z);
        // No ar, o chão fica mais baixo que os pés.
        if (!villager.onGround()) {
            floor = BlockPos.containing(ahead.x, Math.floor(villager.getY()) - 1, ahead.z);
        }
        return IceFinder.isSkateable(level, floor);
    }

    private void animate(Trick trick) {
        villager.setAttached(SkaterData.ANIMATION, villager.level().getGameTime() << 4 | trick.ordinal());
    }

    private void stop(int cooldown) {
        phase = Phase.IDLE;
        timer = cooldown;
        target = null;
        villager.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        villager.removeAttached(SkaterData.ANIMATION);
    }
}
