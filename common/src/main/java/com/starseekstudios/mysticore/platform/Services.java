package com.starseekstudios.mysticore.platform;

import com.starseekstudios.mysticore.Constants;
import com.starseekstudios.mysticore.platform.services.IAudienceHelper;
import com.starseekstudios.mysticore.platform.services.IBlockHelper;
import com.starseekstudios.mysticore.platform.services.ICommandArgumentHelper;
import com.starseekstudios.mysticore.platform.services.IEntityHelper;
import com.starseekstudios.mysticore.platform.services.IPermissionHelper;
import com.starseekstudios.mysticore.platform.services.IPlatformHelper;
import com.starseekstudios.mysticore.platform.services.IPlayerHelper;
import com.starseekstudios.mysticore.platform.services.ISchedulerHelper;
import com.starseekstudios.mysticore.platform.services.IServerHelper;
import com.starseekstudios.mysticore.platform.services.ITeamHelper;
import com.starseekstudios.mysticore.platform.services.IWorldHelper;
import com.starseekstudios.mysticore.platform.services.inventory.IInventoryHelper;
import com.starseekstudios.mysticore.platform.services.item.IItemStackHelper;

import java.util.ServiceLoader;

// Service loaders are a built-in Java feature that allow us to locate implementations of an
// interface that vary from one
// environment to another. In the context of MultiLoader we use this feature to access a mock API in
// the common code that
// is swapped out for the platform specific implementation at runtime.
public class Services {

    public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

    public static final IServerHelper SERVER = load(IServerHelper.class);
    public static final IPlayerHelper PLAYER = load(IPlayerHelper.class);
    public static final IItemStackHelper ITEM_STACK = load(IItemStackHelper.class);
    public static final IAudienceHelper AUDIENCE = load(IAudienceHelper.class);

    public static final IPermissionHelper PERMISSION = load(IPermissionHelper.class);
    public static final IInventoryHelper INVENTORY = load(IInventoryHelper.class);
    public static final IWorldHelper WORLD = load(IWorldHelper.class);
    public static final IEntityHelper ENTITY = load(IEntityHelper.class);
    public static final IBlockHelper BLOCK = load(IBlockHelper.class);
    public static final ISchedulerHelper SCHEDULER = load(ISchedulerHelper.class);
    public static final ITeamHelper TEAM = load(ITeamHelper.class);
    public static final ICommandArgumentHelper COMMAND_ARGS = load(ICommandArgumentHelper.class);

    // This code is used to load a service for the current environment. Your implementation of the
    // service must be defined
    // manually by including a text file in META-INF/services named with the fully qualified class
    // name of the service.
    // Inside the file you should write the fully qualified class name of the implementation to load
    // for the platform. For
    // example our file on Forge points to ForgePlatformHelper while Fabric points to
    // FabricPlatformHelper.
    public static <T> T load(Class<T> clazz) {

        final T loadedService = ServiceLoader.load(clazz, clazz.getClassLoader())
                .findFirst()
                .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
        Constants.LOG.debug("Loaded {} for service {}", loadedService, clazz);
        return loadedService;
    }
}
