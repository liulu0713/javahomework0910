
package student;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.*;
        import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GUIView}.
 *
 * <p>Because {@link GUIView} extends {@link JFrame}, all Swing construction
 * must run on the Event Dispatch Thread (EDT). Each test that touches Swing
 * state therefore wraps its assertions in
 * {@link SwingUtilities#invokeAndWait(Runnable)}.</p>
 *
 * <p>Tests focus on the pure accessor/mutator layer of the view — the
 * methods called by {@link GUIController} — rather than on pixel-level
 * rendering.</p>
 *
 * <p>Categories:
 * <ul>
 *   <li>Initial state of all read-accessor defaults</li>
 *   <li>{@code getSelectedSortColumn()} mapping for every combo-box index</li>
 *   <li>{@code updateResultsTable()} row count and content</li>
 *   <li>{@code updateMyList()} list model content</li>
 *   <li>{@code setStatus()} and {@code clearAddField()} / {@code clearRemoveField()}</li>
 * </ul>
 * </p>
 */
public class GUIViewTest {

    private GUIView view;

    @BeforeEach
    void setUp() throws Exception {
        // Build GUIView on the EDT and wait for it to finish
        SwingUtilities.invokeAndWait(() -> view = new GUIView());
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    /**
     * Retrieves a private field from GUIView by name using reflection.
     */
    @SuppressWarnings("unchecked")
    private <T> T field(String name) throws Exception {
        Field f = GUIView.class.getDeclaredField(name);
        f.setAccessible(true);
        return (T) f.get(view);
    }

    private void onEdt(RunnableEx r) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try { r.run(); } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @FunctionalInterface
    interface RunnableEx { void run() throws Exception; }

    // -----------------------------------------------------------------------
    // Initial state
    // -----------------------------------------------------------------------

    @Test
    void initialState_filterValueIsEmpty() throws Exception {
        onEdt(() -> assertEquals("", view.getFilterValue()));
    }

    @Test
    void initialState_filterTextIsEmpty() throws Exception {
        onEdt(() -> assertEquals("", view.getFilterText()));
    }

    @Test
    void initialState_addFieldTextIsEmpty() throws Exception {
        onEdt(() -> assertEquals("", view.getAddFieldText()));
    }

    @Test
    void initialState_removeFieldTextIsEmpty() throws Exception {
        onEdt(() -> assertEquals("", view.getRemoveFieldText()));
    }

    @Test
    void initialState_ascendingIsTrue() throws Exception {
        onEdt(() -> assertTrue(view.isAscending()));
    }

    @Test
    void initialState_selectedTableRowsIsEmpty() throws Exception {
        onEdt(() -> assertEquals(0, view.getSelectedTableRows().length));
    }

    @Test
    void initialState_sortColumnIsName() throws Exception {
        onEdt(() -> assertEquals(GameData.NAME, view.getSelectedSortColumn()));
    }

    // -----------------------------------------------------------------------
    // getSelectedSortColumn – combo index mapping
    // -----------------------------------------------------------------------

    @Test
    void getSelectedSortColumn_index0_name() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(0);
            assertEquals(GameData.NAME, view.getSelectedSortColumn());
        });
    }

    @Test
    void getSelectedSortColumn_index1_rating() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(1);
            assertEquals(GameData.RATING, view.getSelectedSortColumn());
        });
    }

    @Test
    void getSelectedSortColumn_index2_difficulty() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(2);
            assertEquals(GameData.DIFFICULTY, view.getSelectedSortColumn());
        });
    }

    @Test
    void getSelectedSortColumn_index3_rank() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(3);
            assertEquals(GameData.RANK, view.getSelectedSortColumn());
        });
    }

    @Test
    void getSelectedSortColumn_index4_minPlayers() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(4);
            assertEquals(GameData.MIN_PLAYERS, view.getSelectedSortColumn());
        });
    }

    @Test
    void getSelectedSortColumn_index5_maxPlayers() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(5);
            assertEquals(GameData.MAX_PLAYERS, view.getSelectedSortColumn());
        });
    }

    @Test
    void getSelectedSortColumn_index6_minTime() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(6);
            assertEquals(GameData.MIN_TIME, view.getSelectedSortColumn());
        });
    }

    @Test
    void getSelectedSortColumn_index7_maxTime() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(7);
            assertEquals(GameData.MAX_TIME, view.getSelectedSortColumn());
        });
    }

    @Test
    void getSelectedSortColumn_index8_year() throws Exception {
        onEdt(() -> {
            JComboBox<String> combo = field("sortCombo");
            combo.setSelectedIndex(8);
            assertEquals(GameData.YEAR, view.getSelectedSortColumn());
        });
    }

    // -----------------------------------------------------------------------
    // updateResultsTable
    // -----------------------------------------------------------------------

    @Test
    void updateResultsTable_populatesCorrectRowCount() throws Exception {
        BoardGame catan    = new BoardGame("Catan",    1, 3, 4, 60, 120, 2.31, 132, 7.15, 1995);
        BoardGame pandemic = new BoardGame("Pandemic", 2, 2, 4, 45,  60, 2.41,  75, 7.63, 2008);

        onEdt(() -> {
            view.updateResultsTable(List.of(catan, pandemic), GameData.NAME);
            javax.swing.table.DefaultTableModel model = field("tableModel");
            assertEquals(2, model.getRowCount());
        });
    }

    @Test
    void updateResultsTable_firstColumnIsRowNumber() throws Exception {
        BoardGame catan = new BoardGame("Catan", 1, 3, 4, 60, 120, 2.31, 132, 7.15, 1995);

        onEdt(() -> {
            view.updateResultsTable(List.of(catan), GameData.NAME);
            javax.swing.table.DefaultTableModel model = field("tableModel");
            assertEquals(1, model.getValueAt(0, 0)); // row number starts at 1
        });
    }

    @Test
    void updateResultsTable_secondColumnIsName() throws Exception {
        BoardGame catan = new BoardGame("Catan", 1, 3, 4, 60, 120, 2.31, 132, 7.15, 1995);

        onEdt(() -> {
            view.updateResultsTable(List.of(catan), GameData.NAME);
            javax.swing.table.DefaultTableModel model = field("tableModel");
            assertEquals("Catan", model.getValueAt(0, 1));
        });
    }

    @Test
    void updateResultsTable_clearsOldRowsBeforeRefilling() throws Exception {
        BoardGame catan    = new BoardGame("Catan",    1, 3, 4, 60, 120, 2.31, 132, 7.15, 1995);
        BoardGame pandemic = new BoardGame("Pandemic", 2, 2, 4, 45,  60, 2.41,  75, 7.63, 2008);

        onEdt(() -> {
            view.updateResultsTable(List.of(catan, pandemic), GameData.NAME);
            view.updateResultsTable(List.of(catan), GameData.NAME);
            javax.swing.table.DefaultTableModel model = field("tableModel");
            assertEquals(1, model.getRowCount());
        });
    }

    @Test
    void updateResultsTable_emptyList_zeroRows() throws Exception {
        onEdt(() -> {
            view.updateResultsTable(List.of(), GameData.NAME);
            javax.swing.table.DefaultTableModel model = field("tableModel");
            assertEquals(0, model.getRowCount());
        });
    }

    // -----------------------------------------------------------------------
    // updateMyList
    // -----------------------------------------------------------------------

    @Test
    void updateMyList_populatesListModel() throws Exception {
        onEdt(() -> {
            view.updateMyList(List.of("Catan", "Pandemic"));
            DefaultListModel<String> lm = field("listModel");
            assertEquals(2, lm.size());
        });
    }

    @Test
    void updateMyList_clearsOldEntriesFirst() throws Exception {
        onEdt(() -> {
            view.updateMyList(List.of("Catan", "Pandemic", "Gloomhaven"));
            view.updateMyList(List.of("Catan"));
            DefaultListModel<String> lm = field("listModel");
            assertEquals(1, lm.size());
            assertEquals("Catan", lm.getElementAt(0));
        });
    }

    @Test
    void updateMyList_emptyList_clearsModel() throws Exception {
        onEdt(() -> {
            view.updateMyList(List.of("Catan"));
            view.updateMyList(List.of());
            DefaultListModel<String> lm = field("listModel");
            assertEquals(0, lm.size());
        });
    }

    // -----------------------------------------------------------------------
    // setStatus
    // -----------------------------------------------------------------------

    @Test
    void setStatus_updatesStatusLabelText() throws Exception {
        onEdt(() -> {
            view.setStatus("Hello world");
            JLabel label = field("statusLabel");
            assertEquals("Hello world", label.getText());
        });
    }

    @Test
    void setStatus_emptyString_clearsLabel() throws Exception {
        onEdt(() -> {
            view.setStatus("Some text");
            view.setStatus("");
            JLabel label = field("statusLabel");
            assertEquals("", label.getText());
        });
    }

    // -----------------------------------------------------------------------
    // clearAddField / clearRemoveField
    // -----------------------------------------------------------------------

    @Test
    void clearAddField_setsAddFieldToEmpty() throws Exception {
        onEdt(() -> {
            JTextField addField = field("addField");
            addField.setText("3-5");
            view.clearAddField();
            assertEquals("", addField.getText());
        });
    }

    @Test
    void clearRemoveField_setsRemoveFieldToEmpty() throws Exception {
        onEdt(() -> {
            JTextField removeField = field("removeField");
            removeField.setText("2");
            view.clearRemoveField();
            assertEquals("", removeField.getText());
        });
    }

    // -----------------------------------------------------------------------
    // isAscending toggling
    // -----------------------------------------------------------------------

    @Test
    void isAscending_afterSelectingDesc_returnsFalse() throws Exception {
        onEdt(() -> {
            JToggleButton descBtn = field("descBtn");
            descBtn.setSelected(true);
            assertFalse(view.isAscending());
        });
    }

    @Test
    void isAscending_afterSelectingAsc_returnsTrue() throws Exception {
        onEdt(() -> {
            JToggleButton ascBtn  = field("ascBtn");
            JToggleButton descBtn = field("descBtn");
            descBtn.setSelected(true);
            ascBtn.setSelected(true);
            assertTrue(view.isAscending());
        });
    }

    // -----------------------------------------------------------------------
    // getOperator
    // -----------------------------------------------------------------------

    @Test
    void getOperator_defaultIsGreaterThan() throws Exception {
        onEdt(() -> assertEquals(">", view.getOperator()));
    }

    @Test
    void getOperator_afterSelectingContains_returnsTildeEquals() throws Exception {
        onEdt(() -> {
            JComboBox<String> opCombo = field("operatorCombo");
            opCombo.setSelectedItem("~=");
            assertEquals("~=", view.getOperator());
        });
    }
}