package net.qbaesz13.skycore;

import org.slf4j.Logger;

public class SkyCoreRegistryHelper {
    public static void register(Class<?> clazz, Logger logger) {
        logger.info("Registering {}", clazz.getName().substring(clazz.getName().lastIndexOf(".") + 1).replace("$", "."));
    }
}
