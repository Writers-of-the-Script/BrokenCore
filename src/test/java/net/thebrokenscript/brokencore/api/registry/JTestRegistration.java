package net.thebrokenscript.brokencore.api.registry;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.thebrokenscript.brokencore.api.registry.objects.BlockEntry;
import net.thebrokenscript.brokencore.api.registry.objects.EntityEntry;
import net.thebrokenscript.brokencore.api.registry.objects.ItemEntry;
import org.junit.jupiter.api.Test;

import static net.thebrokenscript.brokencore.api.JTestShared.REG;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class JTestRegistration {
    public static final EntityEntry<JTestEntity> TEST_ENTITY = REG.entity(
            "test", JTestEntity::new, b -> {
                b.lang = "Test Entity!! :D";
                b.setRenderer(() -> JTestEntityRenderer::new);
                b.attrs(Mob::createMobAttributes);

                b.attrs(a -> {
                    a.add(Attributes.ARMOR, 10);
                    a.add(Attributes.MAX_HEALTH, 5f);
                    a.add(Attributes.ATTACK_DAMAGE, 30f);
                    a.add(Attributes.ATTACK_KNOCKBACK, 1f);
                    a.add(Attributes.BLOCK_INTERACTION_RANGE, 12);
                });

                b.props(p -> {
                    p.fireImmune();
                    p.clientTrackingRange(30);
                });
            }
    );

    public static final BlockEntry<Block> TEST_BLOCK = REG.defaultBlock(
            "test", b -> {
                b.lang = "Test Block!! :D";

                b.props(p -> {
                    p.destroyTime(20f);
                    p.ignitedByLava();
                    p.randomTicks();
                });

                b.item(i -> {
                    i.lang = "Test Block Item!! :D";

                    i.model(m -> {
                        m.withExistingParent("minecraft:stick");
                    });
                });

                b.model(m -> {
                    m.cubeAll(m.getBlock());
                });
            }
    );

    public static final ItemEntry<Item> TEST_ITEM = REG.defaultItem(
            "test", b -> {
                b.lang = "Test Item!! :D";

                b.props(p -> {
                    p.durability(30);
                    p.fireResistant();
                    p.rarity(Rarity.EPIC);
                });

                b.model(m -> {
                    m.withExistingParent("minecraft:paper");
                });
            }
    );

    @Test
    public void check() {
        assertNotNull(TEST_ENTITY);
        assertNotNull(TEST_BLOCK);
        assertNotNull(TEST_ITEM);

        assertInstanceOf(EntityEntry.class, TEST_ENTITY);
        assertInstanceOf(BlockEntry.class, TEST_BLOCK);
        assertInstanceOf(ItemEntry.class, TEST_ITEM);
    }
}
