package dev.u0addons.feature.skyblock;

import java.lang.invoke.MethodHandleProxies;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Optional;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;

/** Listen only to events already delivered to the optional Hypixel Fabric API. */
public final class LocationFeed {
    enum Area { UNKNOWN, OTHER, SKYBLOCK, GARDEN }
    private static volatile Area area=Area.UNKNOWN;
    static Area current() { return area; }

    static Area classify(String game,String mode) {
        if (!"SKYBLOCK".equals(game)) return Area.OTHER;
        return "garden".equals(mode)?Area.GARDEN:Area.SKYBLOCK;
    }

    public static void register() {
        if (!FabricLoader.getInstance().isModLoaded("hypixel-mod-api")) return;
        try {
            connect();
            ClientPlayConnectionEvents.DISCONNECT.register((handler,client)->area=Area.UNKNOWN);
        } catch (ReflectiveOperationException | IllegalArgumentException ex) {
            LoggerFactory.getLogger("u0addons").warn("Location callback unavailable, using sidebar",ex);
        }
    }

    // Bind the optional API once, keeping its classes out of the normal client classpath.
    @SuppressWarnings("unchecked")
    private static void connect() throws ReflectiveOperationException {
        var callback=Class.forName("net.hypixel.modapi.fabric.event.HypixelModAPICallback");
        var packet=Class.forName("net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket");
        var type=packet.getMethod("getServerType");
        var mode=packet.getMethod("getMode");
        var name=Class.forName("net.hypixel.data.type.ServerType").getMethod("name");
        java.util.function.Consumer<Object> receive=value->{
            if (!packet.isInstance(value)) return;
            try {
                Object server=((Optional<?>)type.invoke(value)).orElse(null);
                String game=server==null?"":(String)name.invoke(server);
                String island=(String)((Optional<?>)mode.invoke(value)).orElse(null);
                area=classify(game,island);
            } catch (ReflectiveOperationException ex) {
                area=Area.UNKNOWN;
                LoggerFactory.getLogger("u0addons").warn("Cannot read location event",ex);
            }
        };
        var handler=MethodHandles.publicLookup().findVirtual(java.util.function.Consumer.class,
            "accept",MethodType.methodType(void.class,Object.class)).bindTo(receive);
        var event=(Event<Object>)callback.getField("EVENT").get(null);
        event.register(MethodHandleProxies.asInterfaceInstance(callback,handler));
    }
}
