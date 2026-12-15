package frostyLib.util;

import net.minecraft.network.chat.Component;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.regex.Pattern;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface TranslationPath {
    String value();

    final class Utils {
        private static final Pattern casePattern = Pattern.compile("(?:^|_)[A-Z]+");
        public static Component component(Object obj) {
            if (obj == null) {
                return Component.empty();
            } else if (obj instanceof Boolean bool) {
                return Component.translatable(bool ? "options.on" : "options.off");
            }
            TranslationPath translationPath = (obj instanceof Enum<?> e ? e.getDeclaringClass() : obj.getClass()).getAnnotation(TranslationPath.class);
            return translationPath == null ? Component.literal(String.valueOf(obj)) : Component.translatable(translationPath.value() + "." + casePattern.matcher(obj.toString()).replaceAll(match -> match.group().toLowerCase()));
        }
    }
}
