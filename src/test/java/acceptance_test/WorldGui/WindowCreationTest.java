//package acceptance_test.WorldGui;
//
//import org.junit.jupiter.api.Test;
//import za.co.wethinkcode.robots.domain.world.World;
//import za.co.wethinkcode.robots.presentation.gui.WorldGUI;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//public class WindowCreationTest {
//    @Test
//    void windowCreation(){
//        World testworld=new World("BP-10,10:11,11");
//        WorldGUI guiworld=new WorldGUI(testworld);
//        assertTrue(guiworld.isVisible());
//    }
//
//    @Test
//    void checkTitle(){
//        World testworld=new World("BP-10,10:11,11");
//        WorldGUI guiworld=new WorldGUI(testworld);
//        assertEquals("Toy Robot", guiworld.getTitle());
//    }
//}
