package acceptance_test.CommandLineArguments;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.server.MultiServers;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class Arguments {

    private String runWithArgs(String[] args){
        ByteArrayOutputStream out =new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        MultiServers.main(args);
        return out.toString().trim();
    }

    @Test
    void NoArguments(){
        String result = runWithArgs(new String[] {});
        assertNotNull(result,"Missing ARGUMENTS");

    }

    @Test
    void incorrectArgument(){
        String result= runWithArgs(new String[]{"-world","1"});
        assertTrue(result.contains("Unkown option: -world"));
        assertFalse(result.contains(" Size: 1"));
    }

    @Test
    void testAllArguments(){
        String [] args={"-port", "5000","-size","2","-o","10,5"};
        Parsing.parse
        assertEquals();
    }

}
