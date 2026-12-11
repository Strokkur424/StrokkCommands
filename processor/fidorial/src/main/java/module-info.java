import net.strokkur.commands.internal.PlatformUtils;
import net.strokkur.commands.internal.arguments.BrigadierArgumentConverter;
import net.strokkur.commands.internal.fidorial.FidorialBrigadierArgumentConverter;
import net.strokkur.commands.internal.fidorial.FidorialPlatformUtils;
import net.strokkur.commands.internal.fidorial.FidorialPrototypeNodeBuilder;
import net.strokkur.commands.internal.fidorial.FidorialStrokkCommandsProcessor;
import net.strokkur.commands.internal.prototype.PrototypeNodeBuilder;
import org.jspecify.annotations.NullMarked;

import javax.annotation.processing.Processor;

@NullMarked
module net.strokkur.commands.processor.fidorial {
  requires net.strokkur.commands.processor.common;
  requires net.strokkur.commands.fidorial;
  requires static com.google.auto.service;

  provides Processor with FidorialStrokkCommandsProcessor;
  provides PlatformUtils with FidorialPlatformUtils;
  provides PrototypeNodeBuilder with FidorialPrototypeNodeBuilder;
  provides BrigadierArgumentConverter with FidorialBrigadierArgumentConverter;
}
