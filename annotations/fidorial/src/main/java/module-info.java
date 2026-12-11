/// Annotations specific to the Fidorial platform.
module net.strokkur.commands.fidorial {
  requires static transitive net.strokkur.commands.common;
  requires static transitive net.strokkur.commands.common.permission;

  exports net.strokkur.commands.fidorial;
  exports net.strokkur.commands.fidorial.arguments;
}
