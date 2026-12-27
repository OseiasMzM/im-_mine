package ima;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

public class ImaMod implements ModInitializer {
    private static final double RAIO = 10.0;
    private static final double VELOCIDADE = 0.5; // blocos por tick

    private static final ResourceKey<Item> CHAVE = ResourceKey.create(
            Registries.ITEM, Identifier.fromNamespaceAndPath("ima", "ima"));

    public static final Item IMA = Registry.register(
            BuiltInRegistries.ITEM, CHAVE,
            new Item(new Item.Properties().setId(CHAVE).stacksTo(1)));

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer jogador : server.getPlayerList().getPlayers()) {
                if (!jogador.isSpectator() && jogador.getOffhandItem().getItem() == IMA) {
                    atrair(jogador);
                }
            }
        });
    }

    private static void atrair(ServerPlayer jogador) {
        Vec3 alvo = jogador.position();
        for (ItemEntity item : jogador.level().getEntitiesOfClass(
                ItemEntity.class, jogador.getBoundingBox().inflate(RAIO))) {
            // ignora itens jogados por jogadores
            if (item.getOwner() != null) continue;

            Vec3 caminho = alvo.subtract(item.position());
            double distancia = caminho.length();
            if (distancia > RAIO || distancia < 0.1) continue;

            Vec3 destino = item.position().add(
                    caminho.scale(Math.min(VELOCIDADE, distancia) / distancia));
            item.setDeltaMovement(Vec3.ZERO);
            item.teleportTo(destino.x, destino.y, destino.z);
        }
    }
}
