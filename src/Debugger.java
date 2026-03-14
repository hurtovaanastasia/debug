import java.util.*;

public class Debugger {
    private static int depth = 0;
    private static Map<String, Long> timers = new HashMap<>();
    private static boolean enabled = true;
    private static int breakpointCounter = 0;

    public static void setEnabled(boolean mode) {
        enabled = mode;
        if (enabled) {
            System.out.println("Режим отладки ВКЛЮЧЕН");
        }
    }

    public static void enter(String method, Object... args) {
        if (!enabled) return;
        printIndent();
        System.out.println("→ " + method + " " + Arrays.toString(args));
        depth++;
        timers.put(method, System.nanoTime());
    }

    public static void exit(String method, Object result) {
        if (!enabled) return;
        Long start = timers.get(method);
        if (start != null) {
            double ms = (System.nanoTime() - start) / 1_000_000.0;
            depth--;
            printIndent();
            System.out.println("← " + method + " = " + result + " (time " + ms + " мс)");
        }
    }

    public static void watch(String name, Object value) {
        if (!enabled) return;
        printIndent();
        System.out.println("#" + name + " = " + value);
    }

    public static void check(boolean cond, String msg) {
        if (!enabled) return;
        if (!cond) {
            printIndent();
            System.out.println("ПРОВАЛЕНА ПРОВЕРКА: " + msg);
            printIndent();
            System.out.println("     стек:");
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (int i = 2; i < Math.min(5, stack.length); i++) {
                printIndent();
                System.out.println("       " + stack[i]);
            }
        } else {
            printIndent();
            System.out.println("Проверка пройдена: " + msg);
        }
    }

    public static void breakpoint(String description) {
        if (!enabled) return;
        breakpointCounter++;
        printIndent();
        System.out.println("ТОЧКА ОСТАНОВА #" + breakpointCounter + ": " + description);
        printIndent();
        System.out.println("    стек вызовов:");
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (int i = 2; i < Math.min(6, stack.length); i++) {
            printIndent();
            System.out.println("      " + stack[i]);
        }
    }

    private static void printIndent() {
        for (int i = 0; i < depth; i++) {
            System.out.print("  ");
        }
    }

    public static void reset() {
        depth = 0;
        timers.clear();
        breakpointCounter = 0;
    }
}