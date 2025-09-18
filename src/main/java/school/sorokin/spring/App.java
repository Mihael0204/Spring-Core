package school.sorokin.spring;


import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class App
{
    public static void main( String[] args )
    {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext("school.sorokin.spring");
        System.out.println( "Hello World!" );
    }
}
