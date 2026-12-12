import net.strokkur.commands.internal.PlatformUtils;
import net.strokkur.commands.internal.arguments.ArgumentConverter;
import net.strokkur.commands.internal.minestom.MinestomPlatformUtils;
import net.strokkur.commands.internal.minestom.MinestomPrototypeNodeBuilder;
import net.strokkur.commands.internal.minestom.arguments.MinestomArgumentConverter;
import net.strokkur.commands.internal.prototype.PrototypeNodeBuilder;
import org.jspecify.annotations.NullMarked;

@NullMarked
module net.strokkur.commands.processor.minestom {
  requires net.strokkur.commands.processor.common;
  requires net.strokkur.commands.minestom;
  requires static com.google.auto.service;
  requires java.desktop;
  requires java.rmi;

  exports net.strokkur.commands.internal.minestom;
  exports net.strokkur.commands.internal.minestom.util;

  provides PrototypeNodeBuilder with MinestomPrototypeNodeBuilder;
  provides ArgumentConverter with MinestomArgumentConverter;
  provides PlatformUtils with MinestomPlatformUtils;
}
