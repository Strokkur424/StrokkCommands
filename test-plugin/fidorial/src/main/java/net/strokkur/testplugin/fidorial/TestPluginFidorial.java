package net.strokkur.testplugin.fidorial;

import fr.fidorial.plugin.Plugin;
import fr.fidorial.plugin.PluginContext;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class TestPluginFidorial implements Plugin {
  private @Nullable PluginContext ctx;

  @Override
  public void onLoad(PluginContext context) {
    this.ctx = context;
  }

  @Override
  public void onEnable() {
    PrimitiveCommandBrigadier.register(this.ctx());
  }

  public PluginContext ctx() {
    return Objects.requireNonNull(this.ctx, "no context set");
  }
}
