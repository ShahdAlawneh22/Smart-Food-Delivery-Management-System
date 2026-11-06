
package com.delivery.presentation;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.delivery.domain.Restaurant;
import com.delivery.service.OrderService;

class RestaurantFrameTest {

    private RestaurantFrame frame;

    private OrderService orderService;

    @BeforeEach
    void setUp() throws Exception {

        Assumptions.assumeFalse(
                GraphicsEnvironment.isHeadless(),
                "Swing tests require a graphical environment"
        );

        orderService = mock(OrderService.class);

        SwingUtilities.invokeAndWait(() -> {

            frame = new RestaurantFrame(
                    null,
                    orderService
            );
        });
    }

    @AfterEach
    void tearDown() throws Exception {

        if (frame != null) {

            SwingUtilities.invokeAndWait(
                    () -> frame.dispose()
            );
        }
    }

    private Object getPrivateField(String fieldName) {

        try {

            Field field =
                    RestaurantFrame.class.getDeclaredField(
                            fieldName
                    );

            field.setAccessible(true);

            return field.get(frame);

        } catch (ReflectiveOperationException e) {

            throw new AssertionError(e);
        }
    }

    @Test
    void testRestaurantFrameInitialization()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            assertEquals(
                    "Available Restaurants",
                    frame.getTitle()
            );

            assertEquals(450, frame.getWidth());

            assertEquals(350, frame.getHeight());

            assertFalse(frame.isResizable());

            assertEquals(
                    JFrame.DISPOSE_ON_CLOSE,
                    frame.getDefaultCloseOperation()
            );

            assertNotNull(frame.getContentPane());
        });
    }

    @Test
    void testAvailableRestaurantsLoaded()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            @SuppressWarnings("unchecked")
            List<Restaurant> restaurants =
                    (List<Restaurant>)
                    getPrivateField("availableRestaurants");

            @SuppressWarnings("unchecked")
            DefaultListModel<String> listModel =
                    (DefaultListModel<String>)
                    getPrivateField("restaurantListModel");

            assertNotNull(restaurants);

            assertNotNull(listModel);

            assertFalse(
                    restaurants.isEmpty(),
                    "The test database should contain "
                    + "at least one open restaurant"
            );

            assertEquals(
                    restaurants.size(),
                    listModel.size()
            );

            for (int i = 0; i < restaurants.size(); i++) {

                assertEquals(
                        restaurants.get(i).getName(),
                        listModel.getElementAt(i)
                );
            }
        });
    }

    @Test
    void testRestaurantSelection()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            @SuppressWarnings("unchecked")
            JList<String> restaurantList =
                    (JList<String>)
                    getPrivateField("restaurantList");

            assertNotNull(restaurantList);

            assertTrue(
                    restaurantList.getModel().getSize() > 0
            );

            assertEquals(
                    -1,
                    restaurantList.getSelectedIndex()
            );

            restaurantList.setSelectedIndex(0);

            assertEquals(
                    0,
                    restaurantList.getSelectedIndex()
            );

            assertNotNull(
                    restaurantList.getSelectedValue()
            );

            restaurantList.clearSelection();

            assertEquals(
                    -1,
                    restaurantList.getSelectedIndex()
            );
        });
    }

    @Test
    void testRestaurantListHasMouseListener()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            @SuppressWarnings("unchecked")
            JList<String> restaurantList =
                    (JList<String>)
                    getPrivateField("restaurantList");

            assertNotNull(restaurantList);

            assertTrue(
                    restaurantList.getMouseListeners().length > 0,
                    "Restaurant list should have a mouse listener"
            );
        });
    }

    @Test
    void testSharedOrderService()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            assertSame(
                    orderService,
                    getPrivateField("orderService")
            );

            assertNull(
                    getPrivateField("currentUser")
            );

            assertNotNull(
                    getPrivateField("restaurantService")
            );
        });
    }

    @Test
    void testNullOrderServiceIsRejected()
            throws Exception {

        SwingUtilities.invokeAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new RestaurantFrame(
                            null,
                            null
                    )
            );
        });
    }
}
