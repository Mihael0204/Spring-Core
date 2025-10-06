package school.sorokin.spring;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main
{
    public static void main(String[] args) {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(AppConfig.class);
        OperationsConsoleListener listener = ctx.getBean(OperationsConsoleListener.class);
        listener.run();
    }
}
