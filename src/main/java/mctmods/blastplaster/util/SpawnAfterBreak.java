package mctmods.blastplaster.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

public final class SpawnAfterBreak {
  private static final MethodHandle HANDLE;
  private static final boolean WITH_BREAKER;

  static {
    Method method = find(5);
    WITH_BREAKER = method != null;
    if (!WITH_BREAKER) {
      method = find(4);
    }
    if (method == null) {
      throw new ExceptionInInitializerError("BlockState.spawnAfterBreak not found in either form");
    }
    try {
      HANDLE = MethodHandles.publicLookup().unreflect(method);
    } catch (IllegalAccessException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private SpawnAfterBreak() {}

  @Nullable private static Method find(int parameterCount) {
    for (Method method : BlockBehaviour.BlockStateBase.class.getMethods()) {
      if (method.getName().equals("spawnAfterBreak") && method.getParameterCount() == parameterCount) {
        return method;
      }
    }
    return null;
  }

  public static void call(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropExperience) {
    try {
      if (WITH_BREAKER) {
        HANDLE.invoke(state, level, pos, tool, dropExperience, (Entity) null);
      }
      else {
        HANDLE.invoke(state, level, pos, tool, dropExperience);
      }
    } catch (RuntimeException | Error e) {
      throw e;
    } catch (Throwable e) {
      throw new IllegalStateException(e);
    }
  }
}
